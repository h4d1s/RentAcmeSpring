package com.pixellabs.reservation.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.events.BookingReservedIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.reservation.infrastructure.messaging.RabbitQueues;
import com.pixellabs.reservation.infrastructure.orchestration.models.BookingSagaRequest;
import com.pixellabs.reservation.infrastructure.orchestration.services.BookingSagaStarter;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class BookingReservedIntegrationEventListener {
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;
    private final BookingSagaStarter bookingSagaStarter;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.RESERVATION_BOOKING_RESERVED_QUEUE,
        containerFactory = "rawRabbitListenerContainerFactory"
    )
    public void handle(Message message) {
        MessageProperties props = message.getMessageProperties();
        String messageId = props.getMessageId();
        String eventType = props.getType();
        Object aggregateIdHeader = props.getHeaders().get("aggregateId");
        Object aggregateTypeHeader = props.getHeaders().get("aggregateType");
        String aggregateId = aggregateIdHeader != null ? aggregateIdHeader.toString() : null;
        String aggregateType = aggregateTypeHeader != null ? aggregateTypeHeader.toString() : null;
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        if (inboxEventRepository.existsByMessageId(messageId)) {
            return;
        }
        BookingReservedIntegrationEvent event = objectMapper.readValue(
            payload,
            BookingReservedIntegrationEvent.class
        );
        BookingSagaRequest request = new BookingSagaRequest(
            event.correlateId().toString(),
            event.bookingId().toString(),
            event.userId().toString(),
            event.vehicleId().toString(),
            event.price(),
            event.pickupAt(),
            event.returnAt()
        );
        bookingSagaStarter.start(request);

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