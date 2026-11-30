package com.pixellabs.reservation.application.booking.commands;

import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import com.pixellabs.reservation.application.useCases.bookings.commands.completeBooking.CompleteBookingHandler;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.bookingAggregate.BookingStatus;
import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
public class CompleteBookingCommandHandlerTests {
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private OutboxEventRepository outboxEventRepository;

    @InjectMocks
    private CompleteBookingHandler handler;

    @Test
    void handle_WhenBookingExists_ShouldCompleteBooking()
        throws ReservationDomainException, BadRequestException {
        // Arrange
        UUID bookingId = UUID.randomUUID();
        Booking booking = createBooking();
        booking.confirm();
        booking.pickUp();
        booking.returnVehicle(1000);

        when(bookingRepository.findById(bookingId))
            .thenReturn(Optional.of(booking));

        // Act
        handler.handle(bookingId);

        // Assert
        assertThat(booking.getStatus())
            .isEqualTo(BookingStatus.COMPLETED);
    }

    @Test
    void handle_WhenBookingDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        UUID bookingId = UUID.randomUUID();

        when(bookingRepository.findById(bookingId))
            .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> handler.handle(bookingId))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void handle_WhenBookingIsAlreadyCompleted_ShouldThrowReservationDomainException() throws ReservationDomainException {
        // Arrange
        UUID bookingId = UUID.randomUUID();
        Booking booking = createBooking();
        booking.confirm();
        booking.pickUp();
        booking.returnVehicle(1000);
        booking.complete();

        when(bookingRepository.findById(bookingId))
            .thenReturn(Optional.of(booking));

        // Act & Assert
        assertThatThrownBy(() -> handler.handle(bookingId))
            .isInstanceOf(ReservationDomainException.class);

        assertThat(booking.getStatus())
            .isEqualTo(BookingStatus.COMPLETED);
    }

    @Test
    void handle_WhenBookingIsCanceled_ShouldThrowReservationDomainException() throws ReservationDomainException {
        // Arrange
        UUID bookingId = UUID.randomUUID();
        Booking booking = createBooking();
        booking.cancel();

        when(bookingRepository.findById(bookingId))
            .thenReturn(Optional.of(booking));

        // Act & Assert
        assertThatThrownBy(() -> handler.handle(bookingId))
            .isInstanceOf(ReservationDomainException.class);

        assertThat(booking.getStatus())
            .isEqualTo(BookingStatus.CANCELED);
    }

    private Booking createBooking() throws ReservationDomainException {
        return new Booking(
            UUID.randomUUID(),
            UUID.randomUUID(),
            Instant.now().plus(1, ChronoUnit.DAYS),
            Instant.now().plus(3, ChronoUnit.DAYS)
        );
    }
}
