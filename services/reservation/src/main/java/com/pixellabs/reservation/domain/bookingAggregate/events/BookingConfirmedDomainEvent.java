package com.pixellabs.reservation.domain.bookingAggregate.events;

import com.pixellabs.reservation.domain.bookingAggregate.Booking;

public record BookingConfirmedDomainEvent(
    Booking booking
) {}