package com.oriontek.customers.customer.domain;

public record AddressDetails(String label, String street, String city, String state, String postalCode, String country) {

    public AddressDetails {
        label = TextNormalizer.optional(label);
        street = TextNormalizer.required(street);
        city = TextNormalizer.required(city);
        state = TextNormalizer.optional(state);
        postalCode = TextNormalizer.optional(postalCode);
        country = TextNormalizer.required(country);
    }
}
