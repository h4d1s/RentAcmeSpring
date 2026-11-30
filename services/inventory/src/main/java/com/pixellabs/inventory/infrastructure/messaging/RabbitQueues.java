package com.pixellabs.inventory.infrastructure.messaging;

public class RabbitQueues {
    private RabbitQueues() {}

    public static final String INVENTORY_BOOKING_CANCELED_QUEUE = "inventory.booking.canceled.queue";
    public static final String INVENTORY_BOOKING_COMPLETED_QUEUE = "inventory.booking.completed.queue";
    public static final String INVENTORY_BOOKING_EXPIRED_QUEUE = "inventory.booking.expired.queue";
    public static final String INVENTORY_BOOKING_NO_SHOW_QUEUE = "inventory.booking.no-show.queue";
    public static final String INVENTORY_BOOKING_RETURNED_QUEUE = "inventory.booking.returned.queue";

    public static final String INVENTORY_VEHICLE_LOCK_COMMAND_QUEUE  = "inventory.vehicle.lock.command.queue";
    public static final String INVENTORY_VEHICLE_LOCK_COMMAND_DLQ = INVENTORY_VEHICLE_LOCK_COMMAND_QUEUE + ".dlq";
    public static final String INVENTORY_VEHICLE_UNLOCK_COMMAND_QUEUE  = "inventory.vehicle.unlock.command.queue";
    public static final String INVENTORY_VEHICLE_UNLOCK_COMMAND_DLQ = INVENTORY_VEHICLE_UNLOCK_COMMAND_QUEUE + ".dlq";
    public static final String INVENTORY_VEHICLE_UNLOCK_QUEUE = "reservation.booking.reserved.queue";
}
