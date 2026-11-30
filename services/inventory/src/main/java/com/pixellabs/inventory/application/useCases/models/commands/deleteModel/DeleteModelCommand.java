package com.pixellabs.inventory.application.useCases.models.commands.deleteModel;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteModelCommand(
    @NotNull UUID id
) {}
