package com.pixellabs.libs.eventbus.commands;

import com.pixellabs.libs.eventbus.events.IntegrationEvent;

import java.util.UUID;

public record ConfirmBookingIntegrationCommand(
    UUID correlateId,
    UUID bookingId
) implements IntegrationEvent {
    @Override
    public String eventType() {
        return "";
    }
}