package com.pixellabs.reservation.application.useCases.bookings.commands.markBookingNoShow;

import java.util.UUID;

public record MarkBookingNoShowCommand(
    UUID id
) {}