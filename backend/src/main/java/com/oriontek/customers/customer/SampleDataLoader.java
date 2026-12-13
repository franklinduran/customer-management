package com.oriontek.customers.customer;

import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.shared.cqrs.Mediator;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBooleanProperty("oriontek.sample-data.enabled")
class SampleDataLoader implements ApplicationRunner {

    private final Mediator mediator;
    private final CustomerRepository customers;

    SampleDataLoader(Mediator mediator, CustomerRepository customers) {
        this.mediator = mediator;
        this.customers = customers;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (customers.count() == 0) {
            SampleCustomers.all().forEach(mediator::send);
        }
    }
}
