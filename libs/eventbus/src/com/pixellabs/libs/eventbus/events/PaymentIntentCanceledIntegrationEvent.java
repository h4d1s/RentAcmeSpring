package com.pixellabs.libs.eventbus.events;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PaymentIntentCanceledIntegrationEvent(
    @NotNull
    UUID correlateId,
    @NotNull
    UUID bookingId,
    @NotNull
    UUID paymentId
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "payment-intent.canceled";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
