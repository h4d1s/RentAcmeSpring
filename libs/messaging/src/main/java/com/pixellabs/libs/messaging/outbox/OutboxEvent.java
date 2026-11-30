package com.pixellabs.libs.messaging.outbox;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String aggregateType;
    private String aggregateId;
    private String eventType;
    @Column(columnDefinition = "TEXT")
    private String payload;
    private Instant createdAt;
    private Instant publishedAt;
    @Enumerated(EnumType.STRING)
    private OutboxEventStatus status;
    private Integer retryCount = 0;
    private Instant nextAttemptAt;
    @Column(columnDefinition = "TEXT")
    private String lastError;

    public OutboxEvent(
        String aggregateType,
        String aggregateId,
        String eventType,
        String payload) {
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;

        this.createdAt = Instant.now();
        this.nextAttemptAt = this.createdAt;
        this.status = OutboxEventStatus.PENDING;
        this.retryCount = 0;
    }
}