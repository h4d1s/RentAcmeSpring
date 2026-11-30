package com.pixellabs.inventory.application.useCases.vehicles.commands.deleteVehicle;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteVehicleCommand(
    @NotNull UUID id
) {}