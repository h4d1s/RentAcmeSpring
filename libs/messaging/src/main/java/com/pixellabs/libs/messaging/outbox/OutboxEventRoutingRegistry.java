package com.pixellabs.libs.messaging.outbox;

public interface OutboxEventRoutingRegistry {
    OutboxEventRoute routeFor(String eventType);
    Class<?> getEventClass(String eventType);
}
