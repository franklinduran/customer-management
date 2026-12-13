package com.oriontek.customers.customer.domain;

import com.oriontek.customers.shared.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomerRepositoryTest {

    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final Customer customer = new Customer("Ana", "ana@example.com", null);

    @BeforeEach
    void callRealDefaultMethod() {
        when(repository.saveWithUniqueEmail(any())).thenCallRealMethod();
    }

    @Test
    void returnsTheSavedCustomer() {
        when(repository.saveAndFlush(customer)).thenReturn(customer);

        Result<Customer> result = repository.saveWithUniqueEmail(customer);

        assertThat(result.success()).isTrue();
        assertThat(result.data()).isSameAs(customer);
    }

    @Test
    void reportsTheUniqueEmailConstraintAsABusinessError() {
        var cause = new SQLException("Unique index or primary key violation: \"PUBLIC.UK_CUSTOMERS_EMAIL ON ...\"");
        when(repository.saveAndFlush(customer)).thenThrow(new DataIntegrityViolationException("duplicate", cause));

        Result<Customer> result = repository.saveWithUniqueEmail(customer);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo("EMAIL_ALREADY_EXISTS");
        assertThat(result.error().message()).contains("ana@example.com");
    }

    @Test
    void rethrowsOtherIntegrityViolations() {
        var violation = new DataIntegrityViolationException("other", new SQLException("NULL not allowed for NAME"));
        when(repository.saveAndFlush(customer)).thenThrow(violation);

        assertThatThrownBy(() -> repository.saveWithUniqueEmail(customer)).isSameAs(violation);
    }
}
