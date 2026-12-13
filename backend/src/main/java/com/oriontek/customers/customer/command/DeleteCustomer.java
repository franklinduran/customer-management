package com.oriontek.customers.customer.command;

import com.oriontek.customers.shared.cqrs.Command;

public record DeleteCustomer(Long customerId) implements Command<Void> {}
