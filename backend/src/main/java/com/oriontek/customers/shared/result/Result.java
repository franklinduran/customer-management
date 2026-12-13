package com.oriontek.customers.shared.result;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Objects;
import java.util.function.Function;

public record Result<T>(boolean success, T data, ResultError error) {

    public Result {
        if (success && error != null) {
            throw new IllegalArgumentException("A successful result cannot carry an error");
        }
        if (!success) {
            Objects.requireNonNull(error, "A failed result requires an error");
            if (data != null) {
                throw new IllegalArgumentException("A failed result cannot carry data");
            }
        }
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(true, data, null);
    }

    public static Result<Void> ok() {
        return new Result<>(true, null, null);
    }

    public static <T> Result<T> fail(ResultError error) {
        return new Result<>(false, null, error);
    }

    @JsonIgnore
    public boolean isFailure() {
        return !success;
    }

    public <R> Result<R> map(Function<? super T, ? extends R> mapper) {
        return success ? ok(mapper.apply(data)) : fail(error);
    }

    public <R> Result<R> flatMap(Function<? super T, Result<R>> mapper) {
        return success ? mapper.apply(data) : fail(error);
    }
}
