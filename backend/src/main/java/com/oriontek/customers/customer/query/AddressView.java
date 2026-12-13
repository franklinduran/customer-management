package com.oriontek.customers.customer.query;

public record AddressView(Long id, String label, String street, String city, String state, String postalCode,
                          String country) {}
