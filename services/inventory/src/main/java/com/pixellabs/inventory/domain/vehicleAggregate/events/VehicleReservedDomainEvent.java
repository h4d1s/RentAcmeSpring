package com.pixellabs.inventory.domain.vehicleAggregate.events;

import java.util.UUID;

public record VehicleReservedDomainEvent(
    UUID id
) {}