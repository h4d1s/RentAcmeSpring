package com.pixellabs.reservation.infrastructure.messaging;

public class RabbitQueues {
    private RabbitQueues() {}

    public static final String RESERVATION_BOOKING_RESERVED_QUEUE = "reservation.booking.reserved.queue";
    public static final String RESERVATION_BOOKING_RESERVED_DLQ = RESERVATION_BOOKING_RESERVED_QUEUE + ".dlq";
    public static final String RESERVATION_BOOKING_CANCELED_QUEUE = "reservation.booking.canceled.queue";
    public static final String RESERVATION_BOOKING_COMPLETED_QUEUE = "reservation.booking.completed.queue";
    public static final String RESERVATION_BOOKING_FAILED_QUEUE = "reservation.booking.failed.queue";
    public static final String RESERVATION_BOOKING_CONFIRM_COMMAND_QUEUE = "reservation.booking.confirm.command.queue";
    public static final String RESERVATION_BOOKING_CONFIRM_COMMAND_DLQ = RESERVATION_BOOKING_CONFIRM_COMMAND_QUEUE + ".dlq";
    public static final String RESERVATION_BOOKING_RETURNED_QUEUE = "reservation.booking.returned.queue";

    public static final String RESERVATION_PAYMENT_CREATE_INTENT_COMMAND_QUEUE = "reservation.payment-intent.create.command.queue";
    public static final String RESERVATION_PAYMENT_CREATE_INTENT_COMMAND_DLQ = RESERVATION_PAYMENT_CREATE_INTENT_COMMAND_QUEUE + ".dlq";
    public static final String RESERVATION_PAYMENT_INTENT_SUCCEEDED_QUEUE = "reservation.payment-intent.succeeded.queue";
    public static final String RESERVATION_PAYMENT_INTENT_SUCCEEDED_DLQ = RESERVATION_PAYMENT_INTENT_SUCCEEDED_QUEUE + ".dlq";
    public static final String RESERVATION_PAYMENT_INTENT_FAILED_QUEUE = "reservation.payment-intent.failed.queue";
    public static final String RESERVATION_PAYMENT_INTENT_FAILED_DLQ = RESERVATION_PAYMENT_INTENT_FAILED_QUEUE + ".dlq";
}
