package com.example.trainerworkloadservice.exception;

import com.example.trainerworkloadservice.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.net.SocketTimeoutException;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleWorkloadOperationReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleWorkloadOperation(
                new WorkloadOperationException("invalid operation")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("invalid operation");
    }

    @Test
    void handleTrainerNotFoundReturnsNotFound() {
        ResponseEntity<ErrorResponse> response = handler.handleTrainerNotFound(
                new TrainerNotFoundException("john.doe")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void handleTimeoutReturnsRequestTimeout() {
        ResponseEntity<ErrorResponse> response = handler.handleTimeout(new TimeoutException("timeout"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.REQUEST_TIMEOUT);
        assertThat(response.getBody().getMessage()).contains("timed out");
    }

    @Test
    void handleSocketTimeoutReturnsRequestTimeout() {
        ResponseEntity<ErrorResponse> response = handler.handleTimeout(new SocketTimeoutException("socket timeout"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.REQUEST_TIMEOUT);
    }

    @Test
    void handleAsyncRequestTimeoutReturnsRequestTimeout() {
        ResponseEntity<ErrorResponse> response = handler.handleTimeout(new AsyncRequestTimeoutException());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.REQUEST_TIMEOUT);
    }

    @Test
    void handleUnexpectedExceptionNeverReturnsInternalServerError() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpectedException(new NullPointerException("npe"));

        assertThat(response.getStatusCode()).isNotEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Request could not be processed");
    }
}
