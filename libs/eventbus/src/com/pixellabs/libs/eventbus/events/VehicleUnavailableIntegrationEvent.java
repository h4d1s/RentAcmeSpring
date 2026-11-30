package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record VehicleUnavailableIntegrationEvent(
    UUID correlateId,
    UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "vehicle.unavaliable";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
