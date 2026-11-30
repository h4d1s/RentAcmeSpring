package com.pixellabs.libs.messaging.inbox;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class InboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(unique = true)
    private String messageId;
    private String aggregateType;
    private String aggregateId;
    private String eventType;
    @Column(columnDefinition = "TEXT")
    private String payload;
    private Instant receivedAt;
    private Instant processedAt;
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    public InboxEvent(
        String messageId,
        String aggregateType,
        String aggregateId,
        String eventType,
        String payload) {
        this.messageId = messageId;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;

        this.receivedAt = Instant.now();
        this.processedAt = this.receivedAt;
    }
}
