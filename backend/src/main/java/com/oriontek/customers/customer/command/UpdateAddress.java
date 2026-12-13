package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.shared.cqrs.Command;

public record UpdateAddress(Long customerId, Long addressId, AddressDetails details) implements Command<Void> {}
