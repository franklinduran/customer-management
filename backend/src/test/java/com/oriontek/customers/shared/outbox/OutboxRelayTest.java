package com.oriontek.customers.shared.outbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxRelayTest {

    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 3;

    @Mock
    OutboxMessageRepository repository;

    @Mock
    EventPublisher publisher;

    private OutboxRelay relay() {
        return new OutboxRelay(repository, publisher, BATCH_SIZE, MAX_ATTEMPTS);
    }

    private static OutboxMessage message(String eventType) {
        return new OutboxMessage("Customer", 1L, eventType, "{}");
    }

    @Test
    void publishesPendingMessagesInOrderAndMarksThemProcessed() {
        var created = message("CustomerCreated");
        var updated = message("CustomerUpdated");
        when(repository.findByProcessedAtIsNullAndAttemptsLessThanOrderByOccurredAtAsc(MAX_ATTEMPTS, Limit.of(BATCH_SIZE)))
                .thenReturn(List.of(created, updated));

        int published = relay().publishPending();

        assertThat(published).isEqualTo(2);
        var order = inOrder(publisher);
        order.verify(publisher).publish(created);
        order.verify(publisher).publish(updated);
        assertThat(created.getProcessedAt()).isNotNull();
        assertThat(updated.getProcessedAt()).isNotNull();
    }

    @Test
    void aFailedDeliveryKeepsTheMessagePendingAndDoesNotStopTheBatch() {
        var failing = message("CustomerCreated");
        var next = message("CustomerUpdated");
        when(repository.findByProcessedAtIsNullAndAttemptsLessThanOrderByOccurredAtAsc(MAX_ATTEMPTS, Limit.of(BATCH_SIZE)))
                .thenReturn(List.of(failing, next));
        doThrow(new IllegalStateException("broker down")).when(publisher).publish(failing);

        int published = relay().publishPending();

        assertThat(published).isOne();
        assertThat(failing.getProcessedAt()).isNull();
        assertThat(failing.getAttempts()).isOne();
        assertThat(failing.getLastError()).contains("broker down");
        verify(publisher).publish(next);
        assertThat(next.getProcessedAt()).isNotNull();
    }

    @Test
    void doesNothingWhenThereIsNothingPending() {
        when(repository.findByProcessedAtIsNullAndAttemptsLessThanOrderByOccurredAtAsc(MAX_ATTEMPTS, Limit.of(BATCH_SIZE)))
                .thenReturn(List.of());

        assertThat(relay().publishPending()).isZero();
        verifyNoInteractions(publisher);
    }
}
