package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public record PaymentIntentFailedIntegrationEvent(
	UUID correlateId,
	UUID bookingId,
	UUID userId
) implements IntegrationEvent {
	public static final String EVENT_TYPE = "payment-intent.failed";

	@Override
	public String eventType() {
		return EVENT_TYPE;
	}
}