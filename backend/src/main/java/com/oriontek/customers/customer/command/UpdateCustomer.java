package com.oriontek.customers.customer.command;

import com.oriontek.customers.shared.cqrs.Command;

public record UpdateCustomer(Long customerId, String name, String email, String phone) implements Command<Void> {}
