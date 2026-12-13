package com.oriontek.customers.shared.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxMessageRepository repository;
    private final EventPublisher publisher;
    private final int batchSize;
    private final int maxAttempts;

    public OutboxRelay(OutboxMessageRepository repository,
                       EventPublisher publisher,
                       @Value("${oriontek.outbox.batch-size:100}") int batchSize,
                       @Value("${oriontek.outbox.max-attempts:10}") int maxAttempts) {
        this.repository = repository;
        this.publisher = publisher;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    @Scheduled(fixedDelayString = "${oriontek.outbox.poll-interval:5s}")
    @Transactional
    public int publishPending() {
        List<OutboxMessage> pending = repository
                .findByProcessedAtIsNullAndAttemptsLessThanOrderByOccurredAtAsc(maxAttempts, Limit.of(batchSize));
        int published = 0;
        for (OutboxMessage message : pending) {
            try {
                publisher.publish(message);
                message.markProcessed();
                published++;
            } catch (RuntimeException e) {
                message.recordFailedAttempt(e.toString());
                log.warn("Could not publish outbox message {} (attempt {}): {}",
                        message.getId(), message.getAttempts(), e.toString());
            }
        }
        return published;
    }
}
