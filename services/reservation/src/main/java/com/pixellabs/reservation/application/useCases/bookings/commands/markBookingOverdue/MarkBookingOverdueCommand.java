package com.pixellabs.reservation.application.useCases.bookings.commands.markBookingOverdue;

import java.util.UUID;

public record MarkBookingOverdueCommand(
    UUID id
) {}