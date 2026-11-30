package com.pixellabs.inventory.infrastructure.messaging.outbox;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import com.pixellabs.libs.eventbus.events.*;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoute;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoutingRegistry;
import org.springframework.stereotype.Component;

@Component
public class InventoryOutboxEventRoutingRegistry
    implements OutboxEventRoutingRegistry {

    @Override
    public OutboxEventRoute routeFor(String eventType) {
        return switch (eventType) {
            case VehicleLockedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.INVENTORY, RoutingKeys.EVENT_VEHICLE_LOCKED);
            case VehicleUnavailableIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.INVENTORY, RoutingKeys.EVENT_VEHICLE_UNAVAILABLE);
            case VehicleUnlockedIntegrationEvent.EVENT_TYPE ->
                new OutboxEventRoute(Exchanges.INVENTORY, RoutingKeys.EVENT_VEHICLE_UNLOCKED);
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }

    @Override
    public Class<?> getEventClass(String eventType) {
        return switch (eventType) {
            case VehicleLockedIntegrationEvent.EVENT_TYPE ->
                VehicleLockedIntegrationEvent.class;
            case VehicleUnavailableIntegrationEvent.EVENT_TYPE ->
                VehicleUnavailableIntegrationEvent.class;
            case VehicleUnlockedIntegrationEvent.EVENT_TYPE ->
                VehicleUnlockedIntegrationEvent.class;
            default -> throw new IllegalArgumentException(
                "Unknown order event: " + eventType
            );
        };
    }
}