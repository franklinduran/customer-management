package com.oriontek.customers.shared.outbox;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OutboxMessageTest {

    private final OutboxMessage message = new OutboxMessage("Customer", 1L, "CustomerCreated", "{}");

    @Test
    void startsPendingWithAnIdAndTheTimeItOccurred() {
        assertThat(message.getId()).isNotNull();
        assertThat(message.getOccurredAt()).isNotNull();
        assertThat(message.getProcessedAt()).isNull();
        assertThat(message.getAttempts()).isZero();
    }

    @Test
    void countsFailedAttemptsAndKeepsTheLastError() {
        message.recordFailedAttempt("broker down");
        message.recordFailedAttempt("timeout");

        assertThat(message.getAttempts()).isEqualTo(2);
        assertThat(message.getLastError()).isEqualTo("timeout");
    }

    @Test
    void truncatesLongErrorsToTheColumnLength() {
        message.recordFailedAttempt("x".repeat(OutboxMessage.MAX_ERROR_LENGTH + 500));

        assertThat(message.getLastError()).hasSize(OutboxMessage.MAX_ERROR_LENGTH);
    }

    @Test
    void markingItProcessedClearsThePreviousError() {
        message.recordFailedAttempt("broker down");

        message.markProcessed();

        assertThat(message.getProcessedAt()).isNotNull();
        assertThat(message.getLastError()).isNull();
        assertThat(message.getAttempts()).isOne();
    }
}
