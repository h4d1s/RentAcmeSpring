package com.pixellabs.libs.messaging.inbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface InboxEventRepository
    extends JpaRepository<InboxEvent, UUID> {
    boolean existsByMessageId(String messageId);
    void deleteByReceivedAtBefore(Instant cutoff);
}
