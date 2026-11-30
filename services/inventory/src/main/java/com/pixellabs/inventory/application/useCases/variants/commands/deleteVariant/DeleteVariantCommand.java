package com.pixellabs.inventory.application.useCases.variants.commands.deleteVariant;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteVariantCommand(
    @NotNull UUID id
) {}