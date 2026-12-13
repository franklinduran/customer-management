package com.oriontek.customers.shared.outbox;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_messages")
public class OutboxMessage {

    static final int MAX_ERROR_LENGTH = 1000;

    @Id
    private UUID id;

    private String aggregateType;
    private Long aggregateId;
    private String eventType;
    private String payload;
    private Instant occurredAt;
    private Instant processedAt;
    private int attempts;
    private String lastError;

    protected OutboxMessage() {}

    public OutboxMessage(String aggregateType, Long aggregateId, String eventType, String payload) {
        this.id = UUID.randomUUID();
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.occurredAt = Instant.now();
    }

    public void markProcessed() {
        processedAt = Instant.now();
        lastError = null;
    }

    public void recordFailedAttempt(String error) {
        attempts++;
        lastError = error == null ? null : error.substring(0, Math.min(error.length(), MAX_ERROR_LENGTH));
    }

    public UUID getId() {
        return id;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public Long getAggregateId() {
        return aggregateId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public String getLastError() {
        return lastError;
    }
}
