package com.pixellabs.libs.eventbus.commands;

import com.pixellabs.libs.eventbus.events.IntegrationEvent;

import java.util.UUID;

public record UnlockVehicleIntegrationCommand(
    UUID correlateId,
    UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
    @Override
    public String eventType() {
        return "";
    }
}