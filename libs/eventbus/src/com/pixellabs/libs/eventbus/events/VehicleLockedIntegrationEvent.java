package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record VehicleLockedIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "vehicle.locked";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
