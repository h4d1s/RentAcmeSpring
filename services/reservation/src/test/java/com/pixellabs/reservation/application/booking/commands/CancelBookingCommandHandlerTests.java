package com.pixellabs.reservation.application.booking.commands;

import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.pixellabs.reservation.application.useCases.bookings.commands.cancelBooking.CancelBookingHandler;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelBookingCommandHandlerTests {
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private OutboxEventRepository outboxEventRepository;

    @InjectMocks
    private CancelBookingHandler handler;

    @Test
    void handle_WhenBookingExists_ShouldCancelBooking()
        throws ReservationDomainException, BadRequestException {
        // Arrange
        UUID bookingId = UUID.randomUUID();
        Booking booking = createBooking();

        when(bookingRepository.findById(bookingId))
            .thenReturn(Optional.of(booking));
        when(objectMapper.writeValueAsString(any()))
            .thenReturn("{}");
        when(outboxEventRepository.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        handler.handle(bookingId);

        // Assert
        assertThat(booking.getStatus())
            .isEqualTo(BookingStatus.CANCELED);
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
    void handle_WhenBookingIsCompleted_ShouldThrowReservationDomainException() throws ReservationDomainException {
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

    private Booking createBooking() throws ReservationDomainException {
        return new Booking(
            UUID.randomUUID(),
            UUID.randomUUID(),
            Instant.now().plus(1, ChronoUnit.DAYS),
            Instant.now().plus(3, ChronoUnit.DAYS)
        );
    }
}

