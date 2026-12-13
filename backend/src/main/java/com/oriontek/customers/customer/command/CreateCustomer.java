package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.shared.cqrs.Command;

import java.util.List;

public record CreateCustomer(String name, String email, String phone, List<AddressDetails> addresses)
        implements Command<Long> {

    public CreateCustomer {
        addresses = addresses == null ? List.of() : List.copyOf(addresses);
    }
}
