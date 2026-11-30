package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record BookingFailedIntegrationEvent(
	UUID correlateId,
	UUID bookingId
) implements IntegrationEvent {
	@Override
	public String eventType() {
		return "";
	}
}
