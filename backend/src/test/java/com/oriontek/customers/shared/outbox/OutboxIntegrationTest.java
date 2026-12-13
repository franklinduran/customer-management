package com.oriontek.customers.shared.outbox;

import com.oriontek.customers.customer.command.AddAddress;
import com.oriontek.customers.customer.command.CreateCustomer;
import com.oriontek.customers.customer.command.DeleteCustomer;
import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.shared.cqrs.Mediator;
import com.oriontek.customers.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doThrow;

class OutboxIntegrationTest extends IntegrationTest {

    private static final AddressDetails ADDRESS = new AddressDetails(null, "Street 1", "Santiago", null, null, "DR");

    @Autowired
    Mediator mediator;

    @Autowired
    OutboxMessageRepository outbox;

    @Autowired
    OutboxRelay relay;

    @Autowired
    PlatformTransactionManager transactionManager;

    @MockitoSpyBean
    EventPublisher publisher;

    @Test
    void everyCommandStoresItsEventInTheSameTransaction() {
        Long customerId = mediator.send(new CreateCustomer("Ana", "ana@example.com", null, List.of(ADDRESS))).data();
        mediator.send(new AddAddress(customerId, ADDRESS));
        mediator.send(new DeleteCustomer(customerId));

        List<OutboxMessage> messages = outbox.findAll();
        assertThat(messages).extracting(OutboxMessage::getEventType)
                .containsExactlyInAnyOrder("CustomerCreated", "AddressAdded", "CustomerDeleted");
        assertThat(messages).hasSize(3).allSatisfy(message -> {
            assertThat(message.getAggregateType()).isEqualTo("Customer");
            assertThat(message.getAggregateId()).isEqualTo(customerId);
            assertThat(message.getProcessedAt()).isNull();
        });
        assertThat(messages).filteredOn(m -> m.getEventType().equals("CustomerCreated")).singleElement()
                .extracting(OutboxMessage::getPayload).asString()
                .contains("\"email\":\"ana@example.com\"", "\"addresses\"", "\"street\":\"Street 1\"");
    }

    @Test
    void failedCommandsLeaveNoEvents() {
        mediator.send(new CreateCustomer("Ana", "ana@example.com", null, List.of()));
        long before = outbox.count();

        var duplicate = mediator.send(new CreateCustomer("Ana 2", "ANA@example.com", null, List.of()));

        assertThat(duplicate.isFailure()).isTrue();
        assertThat(outbox.count()).isEqualTo(before);
    }

    @Test
    void relayPublishesPendingMessagesOnce() {
        mediator.send(new CreateCustomer("Ana", "ana@example.com", null, List.of(ADDRESS)));

        assertThat(relay.publishPending()).isOne();
        assertThat(outbox.findAll()).isNotEmpty().allSatisfy(message -> assertThat(message.getProcessedAt()).isNotNull());
        assertThat(relay.publishPending()).isZero();
    }

    @Test
    void failedDeliveriesAreRetriedOnTheNextRun() {
        mediator.send(new CreateCustomer("Ana", "ana@example.com", null, List.of()));
        doThrow(new IllegalStateException("broker down")).when(publisher).publish(any());

        assertThat(relay.publishPending()).isZero();
        OutboxMessage failed = outbox.findAll().getFirst();
        assertThat(failed.getAttempts()).isOne();
        assertThat(failed.getLastError()).contains("broker down");

        doCallRealMethod().when(publisher).publish(any());
        assertThat(relay.publishPending()).isOne();
        assertThat(outbox.findAll().getFirst().getProcessedAt()).isNotNull();
    }

    @Test
    void purgeDeletesDeliveredMessagesAndKeepsPendingOnes() {
        mediator.send(new CreateCustomer("Ana", "ana@example.com", null, List.of()));
        relay.publishPending();
        mediator.send(new CreateCustomer("Luis", "luis@example.com", null, List.of()));

        Integer deleted = new TransactionTemplate(transactionManager)
                .execute(status -> outbox.deleteProcessedBefore(Instant.now().plusSeconds(60)));

        assertThat(deleted).isOne();
        assertThat(outbox.findAll()).singleElement()
                .satisfies(pending -> assertThat(pending.getProcessedAt()).isNull());
    }
}
