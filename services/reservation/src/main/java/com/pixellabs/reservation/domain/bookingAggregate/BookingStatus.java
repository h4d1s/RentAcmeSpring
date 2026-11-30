package com.pixellabs.reservation.domain.bookingAggregate;

public enum BookingStatus {
    PENDING_PAYMENT,
    CONFIRMED,
    ACTIVE,
    OVERDUE,
    RETURNED,
    COMPLETED,
    CANCELED,
    NO_SHOW,
    EXPIRED, // Payment expired
    FAILED
}
