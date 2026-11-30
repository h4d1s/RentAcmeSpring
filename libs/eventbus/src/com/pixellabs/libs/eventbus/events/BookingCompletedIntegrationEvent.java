package com.pixellabs.libs.eventbus.events;

import java.time.Instant;
import java.util.UUID;

public record BookingCompletedIntegrationEvent(
	UUID correlateId,
	UUID bookingId,
	UUID vehicleId,
	Instant pickupAt,
	Instant returnAt
) implements IntegrationEvent {
	public static final String EVENT_TYPE = "booking.completed";

	@Override
	public String eventType() {
		return EVENT_TYPE;
	}
}
