package com.pixellabs.inventory.infrastructure.messaging;

public final class RabbitRoutingKeys {
    private RabbitRoutingKeys() {}

    public static final String INVENTORY_VEHICLE_LOCK_COMMAND_DLQ_KEY = "inventory.vehicle.lock.command.dlq";
    public static final String INVENTORY_VEHICLE_UNLOCK_COMMAND_DLQ_KEY = "inventory.vehicle.unlock.command.dlq";
}

