package com.pixellabs.inventory.application.useCases.brands.queries.getBrand;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GetBrandQuery(
    @NotNull UUID id
) {}
