package com.oriontek.customers.customer.domain;

import java.util.Locale;

public final class TextNormalizer {

    private TextNormalizer() {}

    public static String optional(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }

    public static String required(String value) {
        String normalized = optional(value);
        if (normalized == null) {
            throw new IllegalArgumentException("A non-blank value is required");
        }
        return normalized;
    }

    public static String email(String value) {
        return required(value).toLowerCase(Locale.ROOT);
    }
}
