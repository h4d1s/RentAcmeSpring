package com.pixellabs.user.infrastructure.messaging;

public final class RabbitRoutingKeys {
    private RabbitRoutingKeys() {}

    public static final String ACCOUNT_USER_CREATED_DLQ_KEY = "account.user.created.dlq";
}