package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.TextNormalizer;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerUpdated;
import com.oriontek.customers.shared.cqrs.CommandHandler;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class UpdateCustomerHandler implements CommandHandler<UpdateCustomer, Void> {

    private final CustomerRepository customers;
    private final OutboxWriter outbox;

    UpdateCustomerHandler(CustomerRepository customers, OutboxWriter outbox) {
        this.customers = customers;
        this.outbox = outbox;
    }

    @Override
    public Result<Void> handle(UpdateCustomer command) {
        return Lookups.customer(customers, command.customerId()).flatMap(customer -> {
            String email = TextNormalizer.email(command.email());
            if (customers.existsByEmailAndIdNot(email, customer.getId())) {
                return Result.fail(CustomerErrors.emailAlreadyExists(email));
            }
            customer.changeDetails(command.name(), email, command.phone());
            return customers.saveWithUniqueEmail(customer).map(saved -> {
                outbox.append(CustomerUpdated.of(saved));
                return null;
            });
        });
    }
}
