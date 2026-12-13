package com.oriontek.customers.customer.query;

import com.oriontek.customers.shared.cqrs.Query;

public record GetCustomer(Long customerId) implements Query<CustomerView> {}
