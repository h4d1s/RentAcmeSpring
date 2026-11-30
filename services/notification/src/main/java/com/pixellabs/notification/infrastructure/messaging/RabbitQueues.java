package com.pixellabs.notification.infrastructure.messaging;

public class RabbitQueues {
    private RabbitQueues() {}

    public static final String NOTIFICATION_BOOKING_RESERVED_QUEUE = "notification.booking.reserved.queue";
    public static final String NOTIFICATION_BOOKING_RESERVED_QUEUE_DLQ = NOTIFICATION_BOOKING_RESERVED_QUEUE + ".dlq";
    public static final String NOTIFICATION_BOOKING_CANCELED_QUEUE = "notification.booking.canceled.queue";
    public static final String NOTIFICATION_BOOKING_COMPLETED_QUEUE = "notification.booking.completed.queue";
}
