package com.pixellabs.payment.infrastructure.messaging;

public class RabbitQueues {
    private RabbitQueues() {}

    public static final String PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_QUEUE = "payment.payment-intent.create.command.queue";
    public static final String PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_DLQ = PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_QUEUE + ".dlq";
    public static final String PAYMENT_SVC_PAYMENT_INTENT_CREATED_QUEUE = "payment.payment-intent.created.queue";
    public static final String PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_QUEUE = "payment.payment-intent.succeeded.queue";
    public static final String PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_DLQ = PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_QUEUE + ".dlq";    public static final String PAYMENT_SVC_PAYMENT_INTENT_FAILED_QUEUE = "payment.payment-intent.failed.queue";
    public static final String PAYMENT_SVC_PAYMENT_INTENT_FAILED_DLQ = PAYMENT_SVC_PAYMENT_INTENT_FAILED_QUEUE + ".dlq";

    public static final String PAYMENT_SVC_USER_CREATED_QUEUE = "payment.user.created.queue";
}
