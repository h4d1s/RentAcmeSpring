package com.pixellabs.libs.eventbus.events;

import java.util.UUID;

public interface IntegrationEvent {
	UUID correlateId();
	String eventType();
}
