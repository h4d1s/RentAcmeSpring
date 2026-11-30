package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record BookingReturnedIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID userId,
    UUID vehicleId,
    int odometerReading
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "booking.returned";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
