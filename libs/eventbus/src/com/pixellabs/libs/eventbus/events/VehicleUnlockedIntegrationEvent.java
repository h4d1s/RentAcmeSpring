package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record VehicleUnlockedIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "vehicle.unlocked";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
