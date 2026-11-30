package com.pixellabs.reservation.application.useCases.bookings.commands.completeBooking;

import com.pixellabs.libs.eventbus.events.BookingCompletedIntegrationEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import com.pixellabs.reservation.application.exceptions.NotFoundException;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class CompleteBookingHandler {
	private final BookingRepository bookingRepository;
	private final OutboxEventRepository outboxEventRepository;
	private final ObjectMapper objectMapper;
	private final CacheManager cacheManager;

	@Transactional
	public void handle(@NotNull UUID id)
        throws NotFoundException, ReservationDomainException, BadRequestException {
		Booking booking = bookingRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Booking not found."));
		booking.complete();
		bookingRepository.save(booking);

		BookingCompletedIntegrationEvent event = new BookingCompletedIntegrationEvent(
			UUID.randomUUID(),
			booking.getId(),
			booking.getVehicleId(),
			booking.getPickupAt(),
			booking.getReturnAt()
		);
		String serializedEvent = objectMapper.writeValueAsString(event);
		OutboxEvent outbox = new OutboxEvent(
			booking.aggregateType(),
			booking.getId().toString(),
			event.eventType(),
			serializedEvent
		);
		outboxEventRepository.save(outbox);

		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(
				new TransactionSynchronization() {
					@Override
					public void afterCommit() {
						Cache cache = cacheManager.getCache("bookings");
						if (cache != null) {
							cache.evict(id);
						}
					}
				}
			);
		}
	}
}
