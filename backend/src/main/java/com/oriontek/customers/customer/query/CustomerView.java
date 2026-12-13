package com.oriontek.customers.customer.query;

import java.time.Instant;
import java.util.List;

public record CustomerView(Long id, String name, String email, String phone, Instant createdAt, Instant updatedAt,
                           List<AddressView> addresses) {

    public CustomerView {
        addresses = addresses == null ? List.of() : List.copyOf(addresses);
    }

    CustomerView withAddresses(List<AddressView> newAddresses) {
        return new CustomerView(id, name, email, phone, createdAt, updatedAt, newAddresses);
    }
}
