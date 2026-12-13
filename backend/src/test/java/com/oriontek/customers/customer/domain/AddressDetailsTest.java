package com.oriontek.customers.customer.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AddressDetailsTest {

    @Test
    void normalizesEveryField() {
        var details = new AddressDetails(" Home ", " Calle 1 #23 ", " Santiago ", "  ", "", " DR ");

        assertThat(details).isEqualTo(new AddressDetails("Home", "Calle 1 #23", "Santiago", null, null, "DR"));
        assertThat(details.state()).isNull();
        assertThat(details.postalCode()).isNull();
    }

    @Test
    void optionalFieldsMayBeMissing() {
        var details = new AddressDetails(null, "Calle 1", "Santiago", null, null, "DR");

        assertThat(details.label()).isNull();
    }

    @Test
    void requiresStreetCityAndCountry() {
        assertThatThrownBy(() -> new AddressDetails(null, " ", "Santiago", null, null, "DR"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AddressDetails(null, "Calle 1", null, null, null, "DR"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AddressDetails(null, "Calle 1", "Santiago", null, null, ""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
