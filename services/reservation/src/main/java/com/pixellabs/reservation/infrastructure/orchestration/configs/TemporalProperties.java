package com.pixellabs.reservation.infrastructure.orchestration.configs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "temporal")
public record TemporalProperties(
    @Valid Connection connection,
    @NotBlank(message = "Temporal namespace must be configured")
    String namespace
) {
    public record Connection(
        @NotBlank(message = "Temporal connection target must be configured")
        String target
    ) {}
}
