package com.pixellabs.reservation.application.useCases.bookings.commands.pickupBooking;

import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class PickupBookingHandler {
    private final BookingRepository bookingRepository;

    @CacheEvict(value = "bookings", key="#id")
    @Transactional
    public void handle(@NotNull UUID id)
        throws NotFoundException, ReservationDomainException, BadRequestException {
        Booking booking = bookingRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Booking not found."));
        booking.pickUp();
        bookingRepository.save(booking);
    }
}