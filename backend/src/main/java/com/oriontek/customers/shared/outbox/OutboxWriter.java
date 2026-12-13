package com.oriontek.customers.shared.outbox;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OutboxWriter {

    private final OutboxMessageRepository repository;
    private final JsonMapper jsonMapper;

    public OutboxWriter(OutboxMessageRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void append(DomainEvent event) {
        String payload = jsonMapper.writeValueAsString(event);
        repository.save(new OutboxMessage(event.aggregateType(), event.aggregateId(), event.eventType(), payload));
    }
}
