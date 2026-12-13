package com.oriontek.customers.shared.web;

import com.oriontek.customers.shared.result.Result;
import com.oriontek.customers.shared.result.ResultError;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.type;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void optimisticLockFailuresBecomeAConcurrentModificationConflict() {
        var response = handler.handleOptimisticLock(new ObjectOptimisticLockingFailureException(Object.class, 1L));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(error(response).code()).isEqualTo("CONCURRENT_MODIFICATION");
    }

    @Test
    void unexpectedIntegrityViolationsBecomeADataConflict() {
        var exception = new DataIntegrityViolationException("x", new SQLException("FK violation"));

        var response = handler.handleDataIntegrityViolation(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(error(response).code()).isEqualTo("DATA_CONFLICT");
        assertThat(error(response).message()).doesNotContain("FK violation");
    }

    @Test
    void typeMismatchesAreReportedAsFieldViolations() {
        var exception = new MethodArgumentTypeMismatchException("abc", Long.class, "customerId",
                mock(MethodParameter.class), new NumberFormatException());

        var response = handler.handleTypeMismatch(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(error(response).code()).isEqualTo("VALIDATION_FAILED");
        assertThat(error(response).violations()).singleElement()
                .satisfies(violation -> {
                    assertThat(violation.field()).isEqualTo("customerId");
                    assertThat(violation.code()).isEqualTo("TypeMismatch");
                });
    }

    @Test
    void anyOtherExceptionBecomesAGenericInternalError() {
        var response = handler.handleUnexpected(new IllegalStateException("secret stack details"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(error(response)).isEqualTo(ResultError.internal());
    }

    private static ResultError error(ResponseEntity<Object> response) {
        Result<?> body = assertThat(response.getBody()).asInstanceOf(type(Result.class)).actual();
        assertThat(body.success()).isFalse();
        return body.error();
    }
}
