package com.oriontek.customers.customer.api;

final class PhoneFormat {

    static final String REGEX = "^[\\d+()\\-\\s]*$";
    static final String MESSAGE = "may only contain digits, spaces and + ( ) -";

    private PhoneFormat() {}
}
