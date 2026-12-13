package com.oriontek.customers.customer.api;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private static AddressRequest address() {
        return new AddressRequest("Home", "Calle 1", "Santo Domingo", null, null, "DR");
    }

    private static <T> List<String> failedPaths(T request) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        return violations.stream().map(violation -> violation.getPropertyPath().toString()).sorted().toList();
    }

    @Test
    void acceptsAValidCustomer() {
        var request = new CreateCustomerRequest("Ana", "ana@example.com", "+1 (809) 555-0101", List.of(address()));

        assertThat(failedPaths(request)).isEmpty();
    }

    @Test
    void addressesAndPhoneAreOptional() {
        assertThat(failedPaths(new CreateCustomerRequest("Ana", "ana@example.com", null, null))).isEmpty();
    }

    @Test
    void requiresNameAndAValidEmail() {
        var request = new CreateCustomerRequest(" ", "not-an-email", null, List.of());

        assertThat(failedPaths(request)).containsExactly("email", "name");
    }

    @ParameterizedTest
    @ValueSource(strings = {"809-555-ABCD", "809.555.0101", "ext:12"})
    void rejectsPhonesWithOtherCharacters(String phone) {
        assertThat(failedPaths(new UpdateCustomerRequest("Ana", "ana@example.com", phone))).containsExactly("phone");
    }

    @Test
    void validatesEveryNestedAddress() {
        var invalid = new AddressRequest(null, "", "Santiago", null, "1".repeat(21), " ");
        var request = new CreateCustomerRequest("Ana", "ana@example.com", null, List.of(address(), invalid));

        assertThat(failedPaths(request))
                .containsExactly("addresses[1].country", "addresses[1].postalCode", "addresses[1].street");
    }

    @Test
    void limitsTheNumberOfAddressesPerRequest() {
        var request = new CreateCustomerRequest("Ana", "ana@example.com", null, Collections.nCopies(51, address()));

        assertThat(failedPaths(request)).containsExactly("addresses");
    }

    @Test
    void enforcesTheColumnLengths() {
        var request = new UpdateCustomerRequest("n".repeat(121), "a".repeat(145) + "@x.com", "1".repeat(31));

        assertThat(failedPaths(request)).contains("name", "email", "phone");
    }
}
