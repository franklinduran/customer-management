package com.oriontek.customers.shared.outbox;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OutboxWriterTest {

    record NameChanged(Long aggregateId, String name) implements DomainEvent {
        @Override
        public String aggregateType() {
            return "Customer";
        }
    }

    private final OutboxMessageRepository repository = mock(OutboxMessageRepository.class);
    private final OutboxWriter writer = new OutboxWriter(repository, JsonMapper.builder().build());

    @Test
    void storesTheEventAsAJsonMessage() {
        writer.append(new NameChanged(7L, "Ana"));

        var saved = ArgumentCaptor.forClass(OutboxMessage.class);
        verify(repository).save(saved.capture());
        OutboxMessage message = saved.getValue();
        assertThat(message.getAggregateType()).isEqualTo("Customer");
        assertThat(message.getAggregateId()).isEqualTo(7L);
        assertThat(message.getEventType()).isEqualTo("NameChanged");
        assertThat(message.getPayload()).contains("\"name\":\"Ana\"").contains("\"aggregateId\":7");
        assertThat(message.getProcessedAt()).isNull();
    }
}
