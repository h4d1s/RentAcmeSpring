package com.pixellabs.reservation.infrastructure.messaging;

public final class RabbitRoutingKeys {
    private RabbitRoutingKeys() {}

    public static final String RESERVATION_BOOKING_RESERVED_DLQ_KEY = "reservation.booking.reserved.dlq";

    public static final String RESERVATION_PAYMENT_INTENT_CREATE_COMMAND_DLQ_KEY = "reservation.payment-intent.create.command.dlq";
    public static final String RESERVATION_PAYMENT_INTENT_SUCCEEDED_DLQ_KEY = "reservation.payment-intent.succeeded.dlq";
    public static final String RESERVATION_PAYMENT_INTENT_FAILED_DLQ_KEY = "reservation.payment-intent.failed.dlq";
}