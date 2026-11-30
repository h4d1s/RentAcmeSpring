package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record PaymentIntentCreatedIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID userId,
    String paymentIntentId
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "payment-intent.created";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
