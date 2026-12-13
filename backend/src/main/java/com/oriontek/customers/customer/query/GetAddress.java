package com.oriontek.customers.customer.query;

import com.oriontek.customers.shared.cqrs.Query;

public record GetAddress(Long customerId, Long addressId) implements Query<AddressView> {}
