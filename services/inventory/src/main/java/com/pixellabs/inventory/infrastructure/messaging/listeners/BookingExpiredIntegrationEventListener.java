package com.pixellabs.inventory.infrastructure.messaging.listeners;

import com.pixellabs.inventory.application.exceptions.NotFoundException;
import com.pixellabs.inventory.domain.exceptions.InventoryDomainException;
import com.pixellabs.inventory.domain.vehicleAggregate.Vehicle;
import com.pixellabs.inventory.domain.vehicleAggregate.VehicleRepository;
import com.pixellabs.inventory.infrastructure.messaging.RabbitQueues;
import com.pixellabs.libs.eventbus.events.BookingExpiredIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BookingExpiredIntegrationEventListener {
    private final VehicleRepository vehicleRepository;
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.INVENTORY_BOOKING_EXPIRED_QUEUE,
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
        BookingExpiredIntegrationEvent event = objectMapper.readValue(
            payload,
            BookingExpiredIntegrationEvent.class
        );

        UUID vehicleId = UUID.fromString(event.vehicleId().toString());
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new NotFoundException("Vehicle not found."));
        vehicle.returnVehicle();
        vehicleRepository.save(vehicle);

        InboxEvent inboxEvent = new InboxEvent(
            messageId,
            aggregateType,
            aggregateId,
            eventType,
            payload
        );
        inboxEventRepository.save(inboxEvent);
    }
}