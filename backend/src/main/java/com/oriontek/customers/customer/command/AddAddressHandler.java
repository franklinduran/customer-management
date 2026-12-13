package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressAdded;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressSnapshot;
import com.oriontek.customers.shared.cqrs.CommandHandler;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class AddAddressHandler implements CommandHandler<AddAddress, Long> {

    private final CustomerRepository customers;
    private final OutboxWriter outbox;

    AddAddressHandler(CustomerRepository customers, OutboxWriter outbox) {
        this.customers = customers;
        this.outbox = outbox;
    }

    @Override
    public Result<Long> handle(AddAddress command) {
        return Lookups.customer(customers, command.customerId()).map(customer -> {
            Address address = customer.addAddress(command.details());
            customers.flush();
            outbox.append(new AddressAdded(customer.getId(), AddressSnapshot.of(address)));
            return address.getId();
        });
    }
}
