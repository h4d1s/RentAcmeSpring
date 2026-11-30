package com.pixellabs.reservation.infrastructure.orchestration.models;

public enum BookingSagaStatus {
    INITIAL,
    PAYMENT_PENDING,
    PAYMENT_COMPLETED,
    PAYMENT_FAILED,
    CONFIRMED,
    EXPIRED,
    FAILED
}
