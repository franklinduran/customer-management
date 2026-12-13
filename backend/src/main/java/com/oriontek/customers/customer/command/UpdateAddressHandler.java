package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressSnapshot;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressUpdated;
import com.oriontek.customers.shared.cqrs.CommandHandler;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class UpdateAddressHandler implements CommandHandler<UpdateAddress, Void> {

    private final CustomerRepository customers;
    private final OutboxWriter outbox;

    UpdateAddressHandler(CustomerRepository customers, OutboxWriter outbox) {
        this.customers = customers;
        this.outbox = outbox;
    }

    @Override
    public Result<Void> handle(UpdateAddress command) {
        return Lookups.customer(customers, command.customerId())
                .flatMap(customer -> Lookups.address(customer, command.addressId()))
                .map(address -> {
                    address.update(command.details());
                    outbox.append(new AddressUpdated(command.customerId(), AddressSnapshot.of(address)));
                    return null;
                });
    }
}
