package com.pixellabs.libs.messaging.inbox;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class InboxScheduler {
    private final InboxEventRepository inboxEventRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purge() {
        inboxEventRepository.deleteByReceivedAtBefore(Instant.now().minus(Duration.ofDays(7)));
    }
}
