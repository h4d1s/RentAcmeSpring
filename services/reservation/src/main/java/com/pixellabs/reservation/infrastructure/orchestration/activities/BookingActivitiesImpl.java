package com.pixellabs.reservation.infrastructure.orchestration.activities;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import com.pixellabs.libs.eventbus.commands.ConfirmBookingIntegrationCommand;
import com.pixellabs.libs.eventbus.commands.CreatePaymentIntentCommand;
import com.pixellabs.libs.eventbus.events.BookingExpiredIntegrationEvent;
import com.pixellabs.libs.eventbus.events.BookingFailedIntegrationEvent;
import com.pixellabs.reservation.domain.shared.AggregateTypes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingActivitiesImpl implements BookingActivities {
    private final RabbitTemplate rabbitTemplate;

    @Override
    public void requestPayment(CreatePaymentIntentCommand command) {
        log.info(
            "Sending payment command. Correlation ID: {}",
            command.correlateId()
        );
        rabbitTemplate.convertAndSend(
            Exchanges.PAYMENT,
            RoutingKeys.COMMAND_PAYMENT_INTENT_CREATE,
            command,
            message -> {
                message.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                message.getMessageProperties().setType(command.eventType());
                message.getMessageProperties().setContentType("application/json");
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                message.getMessageProperties().setHeader("aggregateId", command.bookingId());
                message.getMessageProperties().setHeader("aggregateType", AggregateTypes.BOOKING);
                return message;
            }
        );
        log.info(
            "Payment command sent. Correlation ID: {}",
            command.correlateId()
        );
    }

    @Override
    public void expireBooking(BookingExpiredIntegrationEvent event) {
        log.info(
            "Sending booking expired event. Correlation ID: {}",
            event.bookingId()
        );
        rabbitTemplate.convertAndSend(
            Exchanges.BOOKING,
            RoutingKeys.EVENT_BOOKING_EXPIRED,
            event,
            message -> {
                message.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                message.getMessageProperties().setType(event.eventType());
                message.getMessageProperties().setContentType("application/json");
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                message.getMessageProperties().setHeader("aggregateId", event.bookingId());
                message.getMessageProperties().setHeader("aggregateType", AggregateTypes.BOOKING);
                return message;
            }
        );
        log.info(
            "Booking expired event sent. Booking ID: {}",
            event.bookingId()
        );
    }

    @Override
    public void confirmBooking(ConfirmBookingIntegrationCommand command) {
        log.info(
            "Sending booking confirm command. Correlation ID: {}",
            command.bookingId()
        );
        rabbitTemplate.convertAndSend(
            Exchanges.BOOKING,
            RoutingKeys.COMMAND_BOOKING_CONFIRM,
            command,
            message -> {
                message.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                message.getMessageProperties().setType(command.eventType());
                message.getMessageProperties().setContentType("application/json");
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                message.getMessageProperties().setHeader("aggregateId", command.bookingId());
                message.getMessageProperties().setHeader("aggregateType", AggregateTypes.BOOKING);
                return message;
            }
        );
        log.info(
            "Booking confirm command sent. Booking ID: {}",
            command.bookingId()
        );
    }

    @Override
    public void failBooking(BookingFailedIntegrationEvent event) {
        log.info(
            "Publishing booking failed event. Booking ID: {}",
            event.bookingId()
        );
        rabbitTemplate.convertAndSend(
            Exchanges.BOOKING,
            RoutingKeys.EVENT_BOOKING_FAILED,
            event,
            message -> {
                message.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                message.getMessageProperties().setType(event.eventType());
                message.getMessageProperties().setContentType("application/json");
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                message.getMessageProperties().setHeader("aggregateId", event.bookingId());
                message.getMessageProperties().setHeader("aggregateType", AggregateTypes.BOOKING);
                return message;
            }
        );
        log.info(
            "Booking failed event published. Booking ID: {}",
            event.bookingId()
        );
    }
}
