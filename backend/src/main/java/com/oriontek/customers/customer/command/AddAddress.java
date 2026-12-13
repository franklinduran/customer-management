package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.shared.cqrs.Command;

public record AddAddress(Long customerId, AddressDetails details) implements Command<Long> {}
