package com.oriontek.customers.customer.command;

import com.oriontek.customers.shared.cqrs.Command;

public record RemoveAddress(Long customerId, Long addressId) implements Command<Void> {}
