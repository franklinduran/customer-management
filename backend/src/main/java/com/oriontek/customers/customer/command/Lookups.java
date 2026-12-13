package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.shared.result.Result;

final class Lookups {

    private Lookups() {}

    static Result<Customer> customer(CustomerRepository customers, Long customerId) {
        return customers.findById(customerId)
                .map(Result::ok)
                .orElseGet(() -> Result.fail(CustomerErrors.customerNotFound(customerId)));
    }

    static Result<Address> address(Customer customer, Long addressId) {
        return customer.findAddress(addressId)
                .map(Result::ok)
                .orElseGet(() -> Result.fail(CustomerErrors.addressNotFound(customer.getId(), addressId)));
    }
}
