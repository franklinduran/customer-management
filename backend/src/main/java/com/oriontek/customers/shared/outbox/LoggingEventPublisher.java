package com.oriontek.customers.shared.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingEventPublisher.class);

    @Override
    public void publish(OutboxMessage message) {
        log.info("Published {} for {} {} (message {}): {}", message.getEventType(), message.getAggregateType(),
                message.getAggregateId(), message.getId(), message.getPayload());
    }
}
