package com.oriontek.customers.customer.query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ListCustomersTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankSearchMeansNoFilter(String search) {
        assertThat(new ListCustomers(search, 0, 10).search()).isNull();
    }

    @Test
    void searchIsStripped() {
        assertThat(new ListCustomers("  ana ", 0, 10).search()).isEqualTo("ana");
    }

    @Test
    void clampsOutOfRangePaging() {
        var query = new ListCustomers(null, -3, 0);
        assertThat(query.page()).isZero();
        assertThat(query.size()).isOne();

        assertThat(new ListCustomers(null, 0, 5_000).size()).isEqualTo(ListCustomers.MAX_PAGE_SIZE);
    }
}
