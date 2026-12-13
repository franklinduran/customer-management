package com.oriontek.customers.shared.web;

import com.oriontek.customers.shared.result.Result;
import com.oriontek.customers.shared.result.ResultError;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

class ResultResponsesTest {

    private static final ResultError NOT_FOUND = ResultError.notFound("CUSTOMER_NOT_FOUND", "Missing");

    @BeforeEach
    void bindRequest() {
        var request = new MockHttpServletRequest("POST", "/api/customers");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void unbindRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void okAnswers200WithTheResultAsBody() {
        Result<String> result = Result.ok("data");

        var response = ResultResponses.ok(result);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(result);
    }

    @Test
    void failuresUseTheStatusOfTheirErrorType() {
        Result<String> result = Result.fail(NOT_FOUND);

        var response = ResultResponses.ok(result);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isSameAs(result);
    }

    @Test
    void createdAnswers201WithTheLocationOfTheNewResource() {
        var response = ResultResponses.created(Result.ok(42L), id -> id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/customers/42"));
    }

    @Test
    void createdDoesNotBuildALocationForFailures() {
        var response = ResultResponses.<Long>created(Result.fail(NOT_FOUND), id -> {
            throw new AssertionError("must not be invoked");
        });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getLocation()).isNull();
    }
}
