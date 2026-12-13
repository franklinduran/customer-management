package com.oriontek.customers.customer.query;

import java.util.List;

public record PageView<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

    public PageView {
        items = List.copyOf(items);
    }

    public static <T> PageView<T> of(List<T> items, int page, int size, long totalItems) {
        int totalPages = (int) ((totalItems + size - 1) / size);
        return new PageView<>(items, page, size, totalItems, totalPages);
    }
}
