package com.oriontek.customers.customer.domain;

import com.oriontek.customers.shared.result.Result;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Locale;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    String UNIQUE_EMAIL_CONSTRAINT = "uk_customers_email";

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    default Result<Customer> saveWithUniqueEmail(Customer customer) {
        try {
            return Result.ok(saveAndFlush(customer));
        } catch (DataIntegrityViolationException e) {
            String cause = String.valueOf(e.getMostSpecificCause().getMessage()).toLowerCase(Locale.ROOT);
            if (cause.contains(UNIQUE_EMAIL_CONSTRAINT)) {
                return Result.fail(CustomerErrors.emailAlreadyExists(customer.getEmail()));
            }
            throw e;
        }
    }
}
