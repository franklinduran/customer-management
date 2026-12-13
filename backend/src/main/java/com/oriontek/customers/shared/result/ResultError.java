package com.oriontek.customers.shared.result;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;
import java.util.Objects;

public record ResultError(@JsonIgnore ErrorType type, String code, String message, List<FieldViolation> violations) {

    public ResultError {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(message, "message");
        violations = violations == null ? List.of() : List.copyOf(violations);
    }

    public static ResultError of(ErrorType type, String code, String message) {
        return new ResultError(type, code, message, List.of());
    }

    public static ResultError validation(List<FieldViolation> violations) {
        return new ResultError(ErrorType.VALIDATION, "VALIDATION_FAILED", "One or more fields are invalid", violations);
    }

    public static ResultError notFound(String code, String message) {
        return of(ErrorType.NOT_FOUND, code, message);
    }

    public static ResultError conflict(String code, String message) {
        return of(ErrorType.CONFLICT, code, message);
    }

    public static ResultError internal() {
        return of(ErrorType.INTERNAL, "INTERNAL_ERROR", "An unexpected error occurred");
    }
}
