package com.oriontek.customers.customer.query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageViewTest {

    @ParameterizedTest(name = "{0} items in pages of {1} -> {2} pages")
    @CsvSource({"0, 10, 0", "1, 10, 1", "10, 10, 1", "11, 10, 2", "25, 10, 3"})
    void computesTheNumberOfPages(long totalItems, int size, int expectedPages) {
        assertThat(PageView.of(List.of(), 0, size, totalItems).totalPages()).isEqualTo(expectedPages);
    }

    @Test
    void itemsCannotBeModified() {
        var items = new ArrayList<>(List.of("a"));
        PageView<String> page = PageView.of(items, 0, 10, 1);
        items.add("b");

        assertThat(page.items()).containsExactly("a");
        var pageItems = page.items();
        assertThatThrownBy(() -> pageItems.add("c")).isInstanceOf(UnsupportedOperationException.class);
    }
}
