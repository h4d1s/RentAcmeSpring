package com.pixellabs.reservation.application.useCases.bookings.commands.markBookingOverdue;

import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Validated
@Service
@RequiredArgsConstructor
public class MarkBookingOverdueHandler {
    private final BookingRepository bookingRepository;
    private final Validator validator;

    @CacheEvict(value = "bookings", key = "#command.id()")
    @Transactional
    public void handle(@Valid MarkBookingOverdueCommand command)
        throws NotFoundException, ReservationDomainException, BadRequestException {
        Set<ConstraintViolation<MarkBookingOverdueCommand>> violations =
            validator.validate(command);
        if (!violations.isEmpty()) {
            throw new BadRequestException("Invalid request data.");
        }

        Booking booking = bookingRepository.findById(command.id())
            .orElseThrow(() -> new NotFoundException("Booking not found."));

        booking.markOverdue();
        bookingRepository.save(booking);
    }
}