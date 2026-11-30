package com.pixellabs.user.application.useCases.users.commands.deleteUser;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteUserCommand (
    @NotNull UUID id
) {}
