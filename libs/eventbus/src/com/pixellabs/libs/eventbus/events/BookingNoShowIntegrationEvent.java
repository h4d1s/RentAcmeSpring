package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record BookingNoShowIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "booking.no-show";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
