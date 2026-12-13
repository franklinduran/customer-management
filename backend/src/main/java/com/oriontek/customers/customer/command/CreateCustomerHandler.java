package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.TextNormalizer;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerCreated;
import com.oriontek.customers.shared.cqrs.CommandHandler;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class CreateCustomerHandler implements CommandHandler<CreateCustomer, Long> {

    private final CustomerRepository customers;
    private final OutboxWriter outbox;

    CreateCustomerHandler(CustomerRepository customers, OutboxWriter outbox) {
        this.customers = customers;
        this.outbox = outbox;
    }

    @Override
    public Result<Long> handle(CreateCustomer command) {
        String email = TextNormalizer.email(command.email());
        if (customers.existsByEmail(email)) {
            return Result.fail(CustomerErrors.emailAlreadyExists(email));
        }

        Customer customer = new Customer(command.name(), email, command.phone());
        command.addresses().forEach(customer::addAddress);
        return customers.saveWithUniqueEmail(customer).map(saved -> {
            outbox.append(CustomerCreated.of(saved));
            return saved.getId();
        });
    }
}
