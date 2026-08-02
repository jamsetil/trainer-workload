package com.example.trainerworkloadservice.logging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionLoggerTest {

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void executeVoidRunsActionSuccessfully() {
        MDC.put("transactionId", "tx-1");
        TransactionLogger.executeVoid("POST /test", "request", () -> {
        });
    }

    @Test
    void executeReturnsValue() {
        MDC.put("transactionId", "tx-2");
        String result = TransactionLogger.execute("GET /test", "request", () -> "ok");

        assertThat(result).isEqualTo("ok");
    }

    @Test
    void executeVoidRethrowsException() {
        MDC.put("transactionId", "tx-3");
        assertThatThrownBy(() -> TransactionLogger.executeVoid("POST /test", "request", () -> {
            throw new IllegalStateException("failed");
        })).isInstanceOf(IllegalStateException.class);
    }
}
