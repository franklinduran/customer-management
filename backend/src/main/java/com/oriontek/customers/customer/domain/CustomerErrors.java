package com.oriontek.customers.customer.domain;

import com.oriontek.customers.shared.result.ResultError;

public final class CustomerErrors {

    private CustomerErrors() {}

    public static ResultError customerNotFound(Long customerId) {
        return ResultError.notFound("CUSTOMER_NOT_FOUND", "Customer " + customerId + " does not exist");
    }

    public static ResultError addressNotFound(Long customerId, Long addressId) {
        return ResultError.notFound("ADDRESS_NOT_FOUND",
                "Address " + addressId + " does not exist for customer " + customerId);
    }

    public static ResultError emailAlreadyExists(String email) {
        return ResultError.conflict("EMAIL_ALREADY_EXISTS", "A customer with email " + email + " already exists");
    }
}
