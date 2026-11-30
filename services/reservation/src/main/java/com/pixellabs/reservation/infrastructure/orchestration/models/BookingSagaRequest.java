package com.pixellabs.reservation.infrastructure.orchestration.models;

import java.math.BigDecimal;
import java.time.Instant;

public record BookingSagaRequest(
    String correlateId,
    String bookingId,
    String userId,
    String vehicleId,
    BigDecimal price,
    Instant pickupAt,
    Instant returnAt
) {}