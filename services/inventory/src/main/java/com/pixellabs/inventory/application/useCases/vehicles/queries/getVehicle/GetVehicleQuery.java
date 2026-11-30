package com.pixellabs.inventory.application.useCases.vehicles.queries.getVehicle;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GetVehicleQuery(
    @NotNull UUID id
) {}
