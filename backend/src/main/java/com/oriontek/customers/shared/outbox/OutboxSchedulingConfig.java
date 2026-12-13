package com.oriontek.customers.shared.outbox;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnBooleanProperty(name = "oriontek.outbox.relay-enabled", matchIfMissing = true)
class OutboxSchedulingConfig {}
