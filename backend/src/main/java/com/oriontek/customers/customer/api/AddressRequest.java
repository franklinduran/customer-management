package com.oriontek.customers.customer.api;

import com.oriontek.customers.customer.domain.AddressDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @Size(max = 50) String label,
        @NotBlank @Size(max = 200) String street,
        @NotBlank @Size(max = 100) String city,
        @Size(max = 100) String state,
        @Size(max = 20) String postalCode,
        @NotBlank @Size(max = 100) String country) {

    AddressDetails toDetails() {
        return new AddressDetails(label, street, city, state, postalCode, country);
    }
}
