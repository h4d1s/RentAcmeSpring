package com.pixellabs.libs.messaging.outbox;

public record OutboxEventRoute(
    String exchange,
    String routingKey
) {}
