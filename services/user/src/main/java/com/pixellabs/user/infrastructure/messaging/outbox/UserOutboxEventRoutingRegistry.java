package com.pixellabs.user.infrastructure.messaging.outbox;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import com.pixellabs.libs.eventbus.events.*;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoute;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoutingRegistry;
import org.springframework.stereotype.Component;

@Component
public class UserOutboxEventRoutingRegistry
    implements OutboxEventRoutingRegistry {

    @Override
    public OutboxEventRoute routeFor(String eventType) {
        return switch (eventType) {
            case UserCreatedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.USER, RoutingKeys.EVENT_USER_CREATED);
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }

    @Override
    public Class<?> getEventClass(String eventType) {
        return switch (eventType) {
            case UserCreatedIntegrationEvent.EVENT_TYPE ->
                UserCreatedIntegrationEvent.class;
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }
}
