package com.pixellabs.reservation.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.commands.ConfirmBookingIntegrationCommand;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import com.pixellabs.reservation.infrastructure.messaging.RabbitQueues;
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
public class ConfirmBookingIntegrationCommandListener {
    private final BookingRepository bookingRepository;
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.RESERVATION_BOOKING_CONFIRM_COMMAND_QUEUE,
        containerFactory = "rawRabbitListenerContainerFactory"
    )
    public void handle(Message message) throws ReservationDomainException {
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
        ConfirmBookingIntegrationCommand command = objectMapper.readValue(
            payload,
            ConfirmBookingIntegrationCommand.class
        );

        UUID bookingId = command.bookingId();
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking not found."));
        booking.confirm();
        bookingRepository.save(booking);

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