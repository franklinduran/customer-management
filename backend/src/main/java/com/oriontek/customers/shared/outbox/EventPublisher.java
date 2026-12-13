package com.oriontek.customers.shared.outbox;

public interface EventPublisher {

    void publish(OutboxMessage message);
}
