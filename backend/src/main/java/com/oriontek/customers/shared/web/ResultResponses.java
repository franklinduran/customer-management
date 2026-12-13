package com.oriontek.customers.shared.web;

import com.oriontek.customers.shared.result.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.function.Function;

public final class ResultResponses {

    private ResultResponses() {}

    public static <T> ResponseEntity<Result<T>> ok(Result<T> result) {
        return result.success() ? ResponseEntity.ok(result) : failure(result);
    }

    public static <T> ResponseEntity<Result<T>> created(Result<T> result, Function<T, Object> idExtractor) {
        if (result.isFailure()) {
            return failure(result);
        }
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(idExtractor.apply(result.data()))
                .toUri();
        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(result);
    }

    private static <T> ResponseEntity<Result<T>> failure(Result<T> result) {
        return ResponseEntity.status(result.error().type().httpStatus()).body(result);
    }
}
