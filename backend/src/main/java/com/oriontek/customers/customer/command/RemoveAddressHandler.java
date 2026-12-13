package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressRemoved;
import com.oriontek.customers.shared.cqrs.CommandHandler;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class RemoveAddressHandler implements CommandHandler<RemoveAddress, Void> {

    private final CustomerRepository customers;
    private final OutboxWriter outbox;

    RemoveAddressHandler(CustomerRepository customers, OutboxWriter outbox) {
        this.customers = customers;
        this.outbox = outbox;
    }

    @Override
    public Result<Void> handle(RemoveAddress command) {
        return Lookups.customer(customers, command.customerId())
                .flatMap(customer -> Lookups.address(customer, command.addressId()).map(address -> {
                    customer.removeAddress(address);
                    outbox.append(new AddressRemoved(command.customerId(), command.addressId()));
                    return null;
                }));
    }
}
