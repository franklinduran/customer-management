package com.oriontek.customers.customer.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCustomerRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 30) @Pattern(regexp = PhoneFormat.REGEX, message = PhoneFormat.MESSAGE) String phone) {}
