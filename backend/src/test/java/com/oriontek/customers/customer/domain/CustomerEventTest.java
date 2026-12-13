package com.oriontek.customers.customer.domain;

import com.oriontek.customers.customer.domain.event.CustomerEvent;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressRemoved;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressSnapshot;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerCreated;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerUpdated;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerEventTest {

    private static final AddressDetails HOME = new AddressDetails("Home", "Calle 1", "Santo Domingo", null, null, "DR");

    @Test
    void customerCreatedCapturesTheCustomerAndItsAddresses() {
        var customer = new Customer("Ana", "ana@example.com", "809-555-0101");
        ReflectionTestUtils.setField(customer, "id", 5L);
        Address home = customer.addAddress(HOME);
        ReflectionTestUtils.setField(home, "id", 50L);

        CustomerCreated event = CustomerCreated.of(customer);

        assertThat(event.customerId()).isEqualTo(5L);
        assertThat(event.email()).isEqualTo("ana@example.com");
        assertThat(event.addresses()).containsExactly(new AddressSnapshot(50L, HOME));
    }

    @Test
    void customerUpdatedCapturesTheCurrentDetails() {
        var customer = new Customer("Ana", "ana@example.com", null);
        ReflectionTestUtils.setField(customer, "id", 5L);

        assertThat(CustomerUpdated.of(customer)).isEqualTo(new CustomerUpdated(5L, "Ana", "ana@example.com", null));
    }

    @Test
    void identifiesTheAggregateAndTheEventType() {
        CustomerEvent event = new AddressRemoved(5L, 50L);

        assertThat(event.aggregateType()).isEqualTo("Customer");
        assertThat(event.aggregateId()).isEqualTo(5L);
        assertThat(event.eventType()).isEqualTo("AddressRemoved");
    }
}
