package com.pixellabs.payment.infrastructure.messaging.outbox;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import com.pixellabs.libs.eventbus.events.PaymentIntentCanceledIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentCreatedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentFailedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentSucceededIntegrationEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoute;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoutingRegistry;
import org.springframework.stereotype.Component;

@Component
public class PaymentOutboxEventRoutingRegistry
    implements OutboxEventRoutingRegistry {

    @Override
    public OutboxEventRoute routeFor(String eventType) {
        return switch (eventType) {
            case PaymentIntentCanceledIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.PAYMENT, RoutingKeys.EVENT_PAYMENT_INTENT_CANCELED);
            case PaymentIntentCreatedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.PAYMENT, RoutingKeys.EVENT_PAYMENT_INTENT_CREATED);
            case PaymentIntentFailedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.PAYMENT, RoutingKeys.EVENT_PAYMENT_INTENT_FAILED);
            case PaymentIntentSucceededIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.PAYMENT, RoutingKeys.EVENT_PAYMENT_INTENT_SUCCEEDED);
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }

    @Override
    public Class<?> getEventClass(String eventType) {
        return switch (eventType) {
            case PaymentIntentCanceledIntegrationEvent.EVENT_TYPE ->
                PaymentIntentCanceledIntegrationEvent.class;
            case PaymentIntentCreatedIntegrationEvent.EVENT_TYPE ->
                PaymentIntentCreatedIntegrationEvent.class;
            case PaymentIntentFailedIntegrationEvent.EVENT_TYPE ->
                PaymentIntentFailedIntegrationEvent.class;
            case PaymentIntentSucceededIntegrationEvent.EVENT_TYPE ->
                PaymentIntentSucceededIntegrationEvent.class;
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }
}