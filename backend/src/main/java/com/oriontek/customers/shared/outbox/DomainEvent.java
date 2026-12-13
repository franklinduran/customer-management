package com.oriontek.customers.shared.outbox;

public interface DomainEvent {

    String aggregateType();

    Long aggregateId();

    default String eventType() {
        return getClass().getSimpleName();
    }
}
