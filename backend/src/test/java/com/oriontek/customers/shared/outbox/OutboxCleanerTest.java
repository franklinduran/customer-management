package com.oriontek.customers.shared.outbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxCleanerTest {

    private static final Instant NOW = Instant.parse("2026-12-12T10:00:00Z");

    @Mock
    OutboxMessageRepository repository;

    @Test
    void deletesMessagesDeliveredBeforeTheRetentionWindow() {
        var cleaner = new OutboxCleaner(repository, Duration.ofDays(7), Clock.fixed(NOW, ZoneOffset.UTC));
        when(repository.deleteProcessedBefore(Instant.parse("2026-12-05T10:00:00Z"))).thenReturn(3);

        int deleted = cleaner.purgeDelivered();

        assertThat(deleted).isEqualTo(3);
        verify(repository).deleteProcessedBefore(Instant.parse("2026-12-05T10:00:00Z"));
    }
}
