package com.oriontek.customers.customer;

import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.shared.cqrs.Mediator;
import com.oriontek.customers.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class SampleDataLoaderTest extends IntegrationTest {

    @Autowired
    Mediator mediator;

    @Autowired
    CustomerRepository customers;

    @Test
    void seedsAnEmptyDatabaseOnlyOnce() {
        var loader = new SampleDataLoader(mediator, customers);

        loader.run(null);
        loader.run(null);

        assertThat(customers.count()).isEqualTo(SampleCustomers.COUNT);
    }
}
