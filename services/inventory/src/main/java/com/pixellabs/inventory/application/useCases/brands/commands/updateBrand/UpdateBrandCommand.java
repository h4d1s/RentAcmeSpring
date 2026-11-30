package com.pixellabs.inventory.application.useCases.brands.commands.updateBrand;

import jakarta.validation.constraints.NotBlank;

public record UpdateBrandCommand(
    @NotBlank String name
) {}
