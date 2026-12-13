package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.customer.domain.Customer;
import org.springframework.test.util.ReflectionTestUtils;

final class HandlerFixtures {

    static final AddressDetails HOME = new AddressDetails("Home", "Calle 1", "Santo Domingo", null, "10101", "DR");
    static final AddressDetails OFFICE = new AddressDetails("Office", "Calle 2", "Santiago", null, null, "DR");

    private HandlerFixtures() {}

    static Customer customer(Long id) {
        Customer customer = new Customer("Ana Martínez", "ana@example.com", "809-555-0101");
        ReflectionTestUtils.setField(customer, "id", id);
        return customer;
    }

    static Address addressOf(Customer customer, Long addressId, AddressDetails details) {
        Address address = customer.addAddress(details);
        ReflectionTestUtils.setField(address, "id", addressId);
        return address;
    }
}
