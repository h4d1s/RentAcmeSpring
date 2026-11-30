package com.pixellabs.reservation.application.useCases.bookings.commands.reserveBooking;

import com.pixellabs.inventory.grpc.GetVehicleResponse;
import com.pixellabs.libs.eventbus.events.BookingReservedIntegrationEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import com.pixellabs.reservation.domain.bookingAggregate.Booking;
import com.pixellabs.reservation.domain.bookingAggregate.BookingRepository;
import com.pixellabs.reservation.domain.bookingAggregate.BookingStatus;
import com.pixellabs.reservation.infrastructure.grpc.client.inventory.InventoryGrpcClientService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class ReserveBookingHandler {
	private final BookingRepository bookingRepository;
	private final InventoryGrpcClientService inventoryGrpcClientService;
	private final OutboxEventRepository outboxEventRepository;
	private final ObjectMapper objectMapper;
	private final CacheManager cacheManager;

	@Transactional
	public Booking handle(@Valid ReserveBookingCommand command)
        throws Exception {
		boolean isVehicleReserved = bookingRepository.isVehicleReserved(
			command.vehicleId(),
			command.pickupAt(),
			command.returnAt(),
			BookingStatus.PENDING_PAYMENT);

		if(isVehicleReserved) {
			throw new Exception("Vehicle unavailable.");
		}

		Booking booking = new Booking(
			command.vehicleId(),
			command.userId(),
			command.pickupAt(),
			command.returnAt()
		);

		GetVehicleResponse response = inventoryGrpcClientService.getVehicle(booking.getVehicleId());
		if (response == null) {
			throw new Exception("Inventory service returned a null vehicle response");
		}

        booking.updatePrice(BigDecimal.valueOf(response.getRentalPricePerDay()));
		bookingRepository.save(booking);

		BookingReservedIntegrationEvent event = new BookingReservedIntegrationEvent(
			UUID.randomUUID(),
			booking.getId(),
			booking.getUserId(),
			booking.getVehicleId(),
			booking.getPickupAt(),
			booking.getReturnAt(),
			booking.getPrice()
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
							cache.evict(booking.getId());
						}
					}
				}
			);
		}
		return booking;
	}
}
