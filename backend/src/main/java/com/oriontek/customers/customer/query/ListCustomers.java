package com.oriontek.customers.customer.query;

import com.oriontek.customers.shared.cqrs.Query;

public record ListCustomers(String search, int page, int size) implements Query<PageView<CustomerView>> {

    public static final int MAX_PAGE_SIZE = 100;

    public ListCustomers {
        search = search == null || search.isBlank() ? null : search.strip();
        page = Math.max(page, 0);
        size = Math.clamp(size, 1, MAX_PAGE_SIZE);
    }
}
