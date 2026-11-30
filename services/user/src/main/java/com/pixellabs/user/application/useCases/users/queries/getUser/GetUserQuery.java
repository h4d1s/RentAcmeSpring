package com.pixellabs.user.application.useCases.users.queries.getUser;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GetUserQuery(
    @NotNull UUID id
)  {}
