package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserCreatedIntegrationEvent(
    @NotNull
    UUID correlateId,
    @NotNull
    UUID id,
    @NotBlank
    String email,
    String firstName,
    String lastName
) implements IntegrationEvent {
    public static final String EVENT_TYPE = "user.created";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }
}
