package com.githubaccess.exception;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClientResponseException;

class GlobalExceptionHandlerTest {

    @Test
    void handleWebClientExceptionReturnsTheOriginalStatusAndErrorMessage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        WebClientResponseException exception = WebClientResponseException.create(
                HttpStatus.BAD_GATEWAY.value(),
                "bad gateway",
                HttpHeaders.EMPTY,
                null,
                StandardCharsets.UTF_8
        );

        ResponseEntity<Map<String, String>> response = handler.handleWebClientException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).containsEntry("error", exception.getMessage());
        assertThat(response.getBody()).containsEntry("status", String.valueOf(HttpStatus.BAD_GATEWAY.value()));
    }

    @Test
    void handleGenericExceptionReturnsInternalServerError() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<Map<String, String>> response = handler.handleGenericException(new RuntimeException("boom"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).containsEntry("error", "An unexpected error occurred: boom");
    }
}
