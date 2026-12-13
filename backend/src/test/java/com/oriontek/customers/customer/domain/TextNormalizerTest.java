package com.oriontek.customers.customer.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TextNormalizerTest {

    @Test
    void optionalStripsSurroundingWhitespace() {
        assertThat(TextNormalizer.optional("  Santo Domingo \t")).isEqualTo("Santo Domingo");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void optionalTurnsBlankValuesIntoNull(String value) {
        assertThat(TextNormalizer.optional(value)).isNull();
    }

    @Test
    void requiredStripsSurroundingWhitespace() {
        assertThat(TextNormalizer.required(" Ana ")).isEqualTo("Ana");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void requiredRejectsBlankValues(String value) {
        assertThatThrownBy(() -> TextNormalizer.required(value)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void emailIsStrippedAndLowerCased() {
        assertThat(TextNormalizer.email("  Ana.Martinez@Example.COM ")).isEqualTo("ana.martinez@example.com");
    }

    @Test
    void emailLowerCasingDoesNotDependOnTheDefaultLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertThat(TextNormalizer.email("INFO@EXAMPLE.COM")).isEqualTo("info@example.com");
        } finally {
            Locale.setDefault(original);
        }
    }
}
