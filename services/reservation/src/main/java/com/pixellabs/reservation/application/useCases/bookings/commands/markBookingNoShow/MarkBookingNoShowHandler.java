package com.pixellabs.reservation.application.useCases.bookings.commands.markBookingNoShow;

import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class MarkBookingNoShowHandler {
    private final BookingRepository bookingRepository;

    @CacheEvict(value = "bookings", key = "#command.id()")
    @Transactional
    public void handle(@Valid MarkBookingNoShowCommand command)
        throws NotFoundException, ReservationDomainException, BadRequestException {
        Booking booking = bookingRepository.findById(command.id())
            .orElseThrow(() -> new NotFoundException("Booking not found."));
        booking.markNoShow();
        bookingRepository.save(booking);
    }
}