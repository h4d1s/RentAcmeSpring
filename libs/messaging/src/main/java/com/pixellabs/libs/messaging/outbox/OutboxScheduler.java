package com.pixellabs.libs.messaging.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxScheduler {
    private final OutboxEventRepository outboxRepository;
    private final OutboxEventPublisher outboxEventPublisher;

    @Scheduled(fixedDelay = 1000)
    public void publishEvents() {
        int BATCH_SIZE = 100;

        List<OutboxEvent> events =
            outboxRepository.findPendingEvents(
                Instant.now(),
                PageRequest.of(0, BATCH_SIZE));

        for (OutboxEvent event : events) {
            outboxEventPublisher.publish(event);
        }
    }
}