package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record BookingCanceledIntegrationEvent(
    UUID correlateId,
	UUID bookingId,
    UUID vehicleId
) implements IntegrationEvent {
	public static final String EVENT_TYPE = "booking.canceled";

	@Override
	public String eventType() {
		return EVENT_TYPE;
	}
}
