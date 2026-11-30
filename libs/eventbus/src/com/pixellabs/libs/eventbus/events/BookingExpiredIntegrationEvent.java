package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record BookingExpiredIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
    @Override
    public String eventType() {
        return "";
    }
}