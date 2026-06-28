package com.example.trainerworkloadservice.logging;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionLoggerTest {

    @Test
    void executeVoidRunsActionSuccessfully() {
        TransactionLogger.executeVoid("POST /test", "request", () -> {
        });
    }

    @Test
    void executeReturnsValue() {
        String result = TransactionLogger.execute("GET /test", "request", () -> "ok");

        assertThat(result).isEqualTo("ok");
    }

    @Test
    void executeVoidRethrowsException() {
        assertThatThrownBy(() -> TransactionLogger.executeVoid("POST /test", "request", () -> {
            throw new IllegalStateException("failed");
        })).isInstanceOf(IllegalStateException.class);
    }
}
