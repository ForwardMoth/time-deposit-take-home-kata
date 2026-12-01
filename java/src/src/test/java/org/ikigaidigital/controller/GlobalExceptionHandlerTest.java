package org.ikigaidigital.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void reportsInvalidParameterType() throws Exception {
        MethodParameter parameter = new MethodParameter(ControllerMethod.class.getMethod("query", Integer.class), 0);
        var exception = new MethodArgumentTypeMismatchException(
            "first", Integer.class, "page", parameter, new NumberFormatException("first")
        );

        var response = handler.handleTypeMismatch(exception,
            new MockHttpServletRequest("GET", "/api/time-deposits"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Invalid request parameter");
        assertThat(response.getBody().getDetail()).contains("page", "Integer");
    }

    @Test
    void hidesUnexpectedExceptionDetailsFromTheResponse() {
        HttpServletRequest request = new MockHttpServletRequest("GET", "/api/time-deposits");

        var response = handler.handleUnexpected(new IllegalStateException("database password"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getDetail()).isEqualTo("An unexpected error occurred.");
        assertThat(response.getBody().getDetail()).doesNotContain("database password");
        assertThat(response.getBody().getInstance()).hasToString("/api/time-deposits");
    }

    public static class ControllerMethod {
        public void query(Integer page) { }
    }
}
