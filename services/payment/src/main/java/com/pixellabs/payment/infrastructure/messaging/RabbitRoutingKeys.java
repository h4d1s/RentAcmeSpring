package com.pixellabs.payment.infrastructure.messaging;

public final class RabbitRoutingKeys {
    private RabbitRoutingKeys() {}

    public static final String PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_DLQ_KEY = "payment.payment-intent.create.command.dlq";
    public static final String PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_DLQ_KEY = "payment.payment-intent.succeeded.dlq";
    public static final String PAYMENT_SVC_PAYMENT_INTENT_FAILED_DLQ_KEY = "payment.payment-intent.failed.dlq";
}