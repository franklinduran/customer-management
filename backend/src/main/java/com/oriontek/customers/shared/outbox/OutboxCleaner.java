package com.oriontek.customers.shared.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
public class OutboxCleaner {

    private static final Logger log = LoggerFactory.getLogger(OutboxCleaner.class);

    private final OutboxMessageRepository repository;
    private final Duration retention;
    private final Clock clock;

    @Autowired
    public OutboxCleaner(OutboxMessageRepository repository,
                         @Value("${oriontek.outbox.retention:7d}") Duration retention) {
        this(repository, retention, Clock.systemUTC());
    }

    OutboxCleaner(OutboxMessageRepository repository, Duration retention, Clock clock) {
        this.repository = repository;
        this.retention = retention;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${oriontek.outbox.cleanup-interval:1h}", initialDelayString = "1m")
    @Transactional
    public int purgeDelivered() {
        Instant cutoff = clock.instant().minus(retention);
        int deleted = repository.deleteProcessedBefore(cutoff);
        if (deleted > 0) {
            log.info("Purged {} delivered outbox messages older than {}", deleted, retention);
        }
        return deleted;
    }
}
