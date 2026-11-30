package com.pixellabs.libs.eventbus.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BookingReservedIntegrationEvent(
	UUID correlateId,
	UUID bookingId,
	UUID userId,
	UUID vehicleId,
	Instant pickupAt,
	Instant returnAt,
	BigDecimal price
) implements IntegrationEvent {
	public static final String EVENT_TYPE = "booking.reserved";

	@Override
	public String eventType() {
		return EVENT_TYPE;
	}
}
