package com.pixellabs.reservation.application.useCases.bookings.commands.returnBooking;

public record ReturnBookingCommand(
    int odometerReading
) {}