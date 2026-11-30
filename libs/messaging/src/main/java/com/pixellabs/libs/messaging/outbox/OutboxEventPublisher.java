package com.pixellabs.libs.messaging.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisher {
    private final OutboxEventRepository outboxRepository;
    private final OutboxEventRoutingRegistry routingRegistry;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public void publish(OutboxEvent event) {
        long confirmTimeoutSeconds = 10;
        int maxRetries = 10;
        long initialBackoffSeconds = 5;
        long maxBackoffSeconds = 3600;

        try {
            OutboxEventRoute route = routingRegistry.routeFor(event.getEventType());
            CorrelationData correlation = new CorrelationData(event.getId().toString());

            Object eventObject = objectMapper.readValue(
                event.getPayload(),
                routingRegistry.getEventClass(event.getEventType())
            );
            rabbitTemplate.convertAndSend(
                route.exchange(),
                route.routingKey(),
                eventObject,
                message -> {
                    message.getMessageProperties().setMessageId(event.getId().toString());
                    message.getMessageProperties().setType(event.getEventType());
                    message.getMessageProperties().setContentType("application/json");
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    message.getMessageProperties().setHeader("aggregateId", event.getAggregateId());
                    message.getMessageProperties().setHeader("aggregateType", event.getAggregateType());
                    return message;
                },
                correlation
            );
            var confirm = correlation.getFuture()
                .get(confirmTimeoutSeconds, TimeUnit.SECONDS);

            if (!confirm.ack()) {
                throw new IllegalStateException("RabbitMQ NACK: " + confirm.reason());
            }
            if (correlation.getReturned() != null) {
                throw new IllegalStateException(
                    "RabbitMQ returned an unroutable message: "
                        + correlation.getReturned().getReplyText());
            }

            event.setStatus(OutboxEventStatus.PUBLISHED);
            event.setPublishedAt(Instant.now());
            outboxRepository.save(event);
        } catch (Exception ex) {
            int retryCount = event.getRetryCount() + 1;
            event.setRetryCount(retryCount);
            event.setLastError(ex.getMessage());

            if (retryCount >= maxRetries) {
                event.setStatus(OutboxEventStatus.FAILED);
                event.setNextAttemptAt(null);
            } else {
                event.setStatus(OutboxEventStatus.PENDING);
                long backoffSeconds = Math.min(
                    initialBackoffSeconds * retryCount,
                    maxBackoffSeconds
                );
                event.setNextAttemptAt(
                    Instant.now().plusSeconds(backoffSeconds)
                );
            }
            outboxRepository.save(event);
        }
    }
}
