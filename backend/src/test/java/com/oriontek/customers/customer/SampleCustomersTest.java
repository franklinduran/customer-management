package com.oriontek.customers.customer;

import com.oriontek.customers.customer.command.CreateCustomer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SampleCustomersTest {

    private final List<CreateCustomer> customers = SampleCustomers.all();

    @Test
    void hasTheExpectedNumberOfCustomers() {
        assertThat(customers).hasSize(SampleCustomers.COUNT);
    }

    @Test
    void namesEmailsAndPhonesAreUnique() {
        assertThat(customers).extracting(CreateCustomer::name).doesNotHaveDuplicates();
        assertThat(customers).extracting(CreateCustomer::email).doesNotHaveDuplicates();
        assertThat(customers).extracting(CreateCustomer::phone).doesNotHaveDuplicates();
    }

    @Test
    void valuesFitTheApiRules() {
        assertThat(customers).allSatisfy(customer -> {
            assertThat(customer.email()).matches("^[a-z0-9.]+@[a-z0-9.-]+\\.(com|example)$");
            assertThat(customer.phone()).matches("^\\d{3}-555-\\d{4}$");
            assertThat(customer.addresses()).hasSizeLessThanOrEqualTo(3);
        });
    }

    @Test
    void includesCustomersWithAndWithoutAddresses() {
        assertThat(customers).anySatisfy(customer -> assertThat(customer.addresses()).isEmpty());
        assertThat(customers).anySatisfy(customer -> assertThat(customer.addresses()).hasSize(3));
    }
}
