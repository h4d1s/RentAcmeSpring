package com.pixellabs.inventory.application.useCases.variants.queries.getVariant;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GetVariantQuery(
    @NotNull UUID id
) {}
