package com.pixellabs.user.infrastructure.messaging;

public class RabbitQueues {
    private RabbitQueues() {}

    public static final String ACCOUNT_USER_CREATED_QUEUE = "account.user.created.queue";
    public static final String ACCOUNT_USER_CREATED_DLQ_QUEUE = ACCOUNT_USER_CREATED_QUEUE + ".dlq";

    public static final String KEYCLOAK_CLIENT_EVENTS_QUEUE = "account.keycloak-client-event-queue";
}
