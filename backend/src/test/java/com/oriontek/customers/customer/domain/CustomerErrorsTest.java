package com.oriontek.customers.customer.domain;

import com.oriontek.customers.shared.result.ErrorType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerErrorsTest {

    @Test
    void customerNotFound() {
        var error = CustomerErrors.customerNotFound(7L);

        assertThat(error.type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(error.code()).isEqualTo("CUSTOMER_NOT_FOUND");
        assertThat(error.message()).contains("7");
    }

    @Test
    void addressNotFound() {
        var error = CustomerErrors.addressNotFound(7L, 3L);

        assertThat(error.type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(error.code()).isEqualTo("ADDRESS_NOT_FOUND");
        assertThat(error.message()).contains("3").contains("7");
    }

    @Test
    void emailAlreadyExists() {
        var error = CustomerErrors.emailAlreadyExists("ana@example.com");

        assertThat(error.type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(error.code()).isEqualTo("EMAIL_ALREADY_EXISTS");
        assertThat(error.violations()).isEmpty();
    }
}
