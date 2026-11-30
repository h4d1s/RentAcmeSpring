package com.pixellabs.inventory.application.useCases.models.queries.getModel;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GetModelQuery(
    @NotNull UUID id
) {}
