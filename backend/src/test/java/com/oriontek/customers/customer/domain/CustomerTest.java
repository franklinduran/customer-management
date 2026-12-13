package com.oriontek.customers.customer.domain;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    private static final AddressDetails HOME = new AddressDetails("Home", "Calle 1", "Santo Domingo", null, null, "DR");
    private static final AddressDetails OFFICE = new AddressDetails("Office", "Calle 2", "Santiago", null, null, "DR");

    @Test
    void normalizesItsDetails() {
        var customer = new Customer("  Ana Martínez ", " Ana@Example.com ", "   ");

        assertThat(customer.getName()).isEqualTo("Ana Martínez");
        assertThat(customer.getEmail()).isEqualTo("ana@example.com");
        assertThat(customer.getPhone()).isNull();
    }

    @Test
    void rejectsMissingRequiredDetails() {
        assertThatThrownBy(() -> new Customer(" ", "ana@example.com", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Customer("Ana", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changeDetailsReplacesAndNormalizesThem() {
        var customer = new Customer("Ana", "ana@example.com", "809-555-0101");

        customer.changeDetails(" Ana M. ", "ANA.M@EXAMPLE.COM", " 809-555-0199 ");

        assertThat(customer.getName()).isEqualTo("Ana M.");
        assertThat(customer.getEmail()).isEqualTo("ana.m@example.com");
        assertThat(customer.getPhone()).isEqualTo("809-555-0199");
    }

    @Test
    void ownsAnyNumberOfAddresses() {
        var customer = new Customer("Ana", "ana@example.com", null);

        Address home = customer.addAddress(HOME);
        Address office = customer.addAddress(OFFICE);

        assertThat(customer.getAddresses()).containsExactly(home, office);
        assertThat(home.details()).isEqualTo(HOME);
        assertThat(office.details()).isEqualTo(OFFICE);
    }

    @Test
    void exposesAddressesAsAReadOnlyCopy() {
        var customer = new Customer("Ana", "ana@example.com", null);
        customer.addAddress(HOME);

        var addresses = customer.getAddresses();
        assertThatThrownBy(addresses::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThat(customer.getAddresses()).hasSize(1);
    }

    @Test
    void findsAnAddressById() {
        var customer = new Customer("Ana", "ana@example.com", null);
        Address home = withId(customer.addAddress(HOME), 10L);
        withId(customer.addAddress(OFFICE), 11L);

        assertThat(customer.findAddress(10L)).containsSame(home);
        assertThat(customer.findAddress(99L)).isEmpty();
    }

    @Test
    void removesOnlyItsOwnAddresses() {
        var customer = new Customer("Ana", "ana@example.com", null);
        Address home = customer.addAddress(HOME);
        Address foreign = new Customer("Luis", "luis@example.com", null).addAddress(OFFICE);

        customer.removeAddress(foreign);
        assertThat(customer.getAddresses()).containsExactly(home);

        customer.removeAddress(home);
        assertThat(customer.getAddresses()).isEmpty();
    }

    @Test
    void updatingAnAddressCountsAsAChangeOfItsCustomer() {
        var customer = new Customer("Ana", "ana@example.com", null);
        Address home = customer.addAddress(HOME);
        Instant before = Instant.parse("2020-01-01T00:00:00Z");
        ReflectionTestUtils.setField(customer, "updatedAt", before);

        home.update(OFFICE);

        assertThat(home.details()).isEqualTo(OFFICE);
        assertThat(customer.getUpdatedAt()).isAfter(before);
    }

    private static Address withId(Address address, Long id) {
        ReflectionTestUtils.setField(address, "id", id);
        return address;
    }
}
