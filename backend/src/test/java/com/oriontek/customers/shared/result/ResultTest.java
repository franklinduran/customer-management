package com.oriontek.customers.shared.result;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResultTest {

    private static final ResultError NOT_FOUND = ResultError.notFound("THING_NOT_FOUND", "Missing");

    @Test
    void successCarriesDataAndNoError() {
        Result<Integer> result = Result.ok(42);

        assertThat(result.success()).isTrue();
        assertThat(result.data()).isEqualTo(42);
        assertThat(result.error()).isNull();
    }

    @Test
    void failureCarriesErrorAndNoData() {
        Result<Integer> result = Result.fail(NOT_FOUND);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.data()).isNull();
        assertThat(result.error()).isEqualTo(NOT_FOUND);
    }

    @Test
    void mapTransformsOnlySuccessfulResults() {
        assertThat(Result.ok(2).map(n -> n * 10).data()).isEqualTo(20);
        assertThat(Result.<Integer>fail(NOT_FOUND).map(n -> n * 10).error()).isEqualTo(NOT_FOUND);
    }

    @Test
    void flatMapShortCircuitsOnFailure() {
        Result<String> chained = Result.<Integer>fail(NOT_FOUND)
                .flatMap(n -> {
                    throw new AssertionError("must not be invoked");
                });

        assertThat(chained.error()).isEqualTo(NOT_FOUND);
        assertThat(Result.ok(1).flatMap(n -> Result.ok("v" + n)).data()).isEqualTo("v1");
    }

    @Test
    void rejectsInconsistentStates() {
        assertThatThrownBy(() -> new Result<>(true, 1, NOT_FOUND)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Result<>(false, null, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Result<>(false, 1, NOT_FOUND)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void errorTypeDefinesHttpStatus() {
        assertThat(ResultError.validation(null).type().httpStatus().value()).isEqualTo(400);
        assertThat(NOT_FOUND.type().httpStatus().value()).isEqualTo(404);
        assertThat(ResultError.conflict("X", "x").type().httpStatus().value()).isEqualTo(409);
        assertThat(ResultError.internal().type().httpStatus().value()).isEqualTo(500);
    }
}
