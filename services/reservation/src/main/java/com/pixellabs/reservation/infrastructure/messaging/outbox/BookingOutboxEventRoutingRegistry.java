package com.pixellabs.reservation.infrastructure.messaging.outbox;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import com.pixellabs.libs.eventbus.events.BookingCanceledIntegrationEvent;
import com.pixellabs.libs.eventbus.events.BookingCompletedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.BookingReservedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.BookingReturnedIntegrationEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoutingRegistry;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoute;
import org.springframework.stereotype.Component;

@Component
public class BookingOutboxEventRoutingRegistry
    implements OutboxEventRoutingRegistry {

    @Override
    public OutboxEventRoute routeFor(String eventType) {
        return switch (eventType) {
            case BookingCanceledIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.BOOKING, RoutingKeys.EVENT_BOOKING_CANCELED);
            case BookingCompletedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.BOOKING, RoutingKeys.EVENT_BOOKING_COMPLETED);
            case BookingReservedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.BOOKING, RoutingKeys.EVENT_BOOKING_RESERVED);
            case BookingReturnedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.BOOKING, RoutingKeys.EVENT_BOOKING_RETURNED);
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }

    @Override
    public Class<?> getEventClass(String eventType) {
        return switch (eventType) {
            case BookingCanceledIntegrationEvent.EVENT_TYPE ->
                BookingCanceledIntegrationEvent.class;
            case BookingCompletedIntegrationEvent.EVENT_TYPE ->
                BookingCompletedIntegrationEvent.class;
            case BookingReservedIntegrationEvent.EVENT_TYPE ->
                BookingReservedIntegrationEvent.class;
            case BookingReturnedIntegrationEvent.EVENT_TYPE ->
                BookingReturnedIntegrationEvent.class;
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }
}
