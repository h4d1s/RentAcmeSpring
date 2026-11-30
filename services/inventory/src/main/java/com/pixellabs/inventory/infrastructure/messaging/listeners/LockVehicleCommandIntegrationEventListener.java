package com.pixellabs.inventory.infrastructure.messaging.listeners;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.vehicleAggregate.Vehicle;
import com.pixellabs.inventory.domain.vehicleAggregate.VehicleRepository;
import com.pixellabs.inventory.infrastructure.messaging.RabbitQueues;
import com.pixellabs.libs.eventbus.commands.LockVehicleIntegrationCommand;
import com.pixellabs.libs.eventbus.events.VehicleLockedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.VehicleUnavailableIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.libs.messaging.outbox.OutboxEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class LockVehicleCommandIntegrationEventListener {
    private final VehicleRepository vehicleRepository;
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.INVENTORY_VEHICLE_LOCK_COMMAND_QUEUE,
        containerFactory = "rawRabbitListenerContainerFactory"
    )
    public void handle(Message message) throws InventoryDomainException {
        MessageProperties props = message.getMessageProperties();
        String messageId = props.getMessageId();
        String eventType = props.getType();
        Object aggregateIdHeader = props.getHeaders().get("aggregateId");
        Object aggregateTypeHeader = props.getHeaders().get("aggregateType");
        String aggregateId = aggregateIdHeader != null ? aggregateIdHeader.toString() : null;
        String aggregateType = aggregateTypeHeader != null ? aggregateTypeHeader.toString() : null;
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        if(inboxEventRepository.existsByMessageId(messageId)) {
            return;
        }
        LockVehicleIntegrationCommand command = objectMapper.readValue(
            payload,
            LockVehicleIntegrationCommand.class
        );

        UUID vehicleId = command.vehicleId();
        UUID bookingId = command.bookingId();
        UUID correlateId = command.correlateId();

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new NotFoundException("Vehicle not found."));

        try {
            vehicle.reserve();
            vehicleRepository.save(vehicle);

            InboxEvent inboxEvent = new InboxEvent(
                messageId,
                aggregateType,
                aggregateId,
                eventType,
                payload
            );
            inboxEventRepository.save(inboxEvent);

            var event = new VehicleLockedIntegrationEvent(
                correlateId,
                bookingId,
                vehicleId);
            String serializedEvent = objectMapper.writeValueAsString(event);
            OutboxEvent outbox = new OutboxEvent(
                vehicle.aggregateType(),
                vehicle.getId().toString(),
                event.eventType(),
                serializedEvent
            );
            outboxEventRepository.save(outbox);
        } catch (Exception e) {
            log.error("Vehicle not available for booking: {}", bookingId);

            var event = new VehicleUnavailableIntegrationEvent(
                correlateId,
                bookingId,
                vehicleId);
            String serializedEvent = objectMapper.writeValueAsString(event);
            OutboxEvent outbox = new OutboxEvent(
                vehicle.aggregateType(),
                vehicle.getId().toString(),
                event.eventType(),
                serializedEvent
            );
            outboxEventRepository.save(outbox);

            log.error("Error: {}", e.getMessage());
        }
    }
}