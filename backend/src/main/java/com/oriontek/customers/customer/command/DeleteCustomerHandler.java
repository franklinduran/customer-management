package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerDeleted;
import com.oriontek.customers.shared.cqrs.CommandHandler;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class DeleteCustomerHandler implements CommandHandler<DeleteCustomer, Void> {

    private final CustomerRepository customers;
    private final OutboxWriter outbox;

    DeleteCustomerHandler(CustomerRepository customers, OutboxWriter outbox) {
        this.customers = customers;
        this.outbox = outbox;
    }

    @Override
    public Result<Void> handle(DeleteCustomer command) {
        return Lookups.customer(customers, command.customerId()).map(customer -> {
            customers.delete(customer);
            outbox.append(new CustomerDeleted(command.customerId()));
            return null;
        });
    }
}
