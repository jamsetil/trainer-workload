package com.example.trainerworkloadservice.logging;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.function.Supplier;

/**
 * Note 6 — transaction-level logging.
 * transactionId is taken from MDC (HTTP X-Transaction-Id or JMS property).
 */
@Slf4j
public final class TransactionLogger {

    public static final String TRANSACTION_ID_KEY = "transactionId";

    private TransactionLogger() {
    }

    public static void executeVoid(String endpoint, Object request, Runnable action) {
        String transactionId = currentTransactionId();
        log.info("[TRANSACTION] id={} endpoint={} request={}", transactionId, endpoint, request);
        try {
            action.run();
            log.info("[TRANSACTION] id={} endpoint={} response=200 OK", transactionId, endpoint);
        } catch (Exception exception) {
            log.error(
                    "[TRANSACTION] id={} endpoint={} response=error message={}",
                    transactionId,
                    endpoint,
                    exception.getMessage()
            );
            throw exception;
        }
    }

    public static <T> T execute(String endpoint, Object request, Supplier<T> action) {
        String transactionId = currentTransactionId();
        log.info("[TRANSACTION] id={} endpoint={} request={}", transactionId, endpoint, request);
        try {
            T response = action.get();
            log.info(
                    "[TRANSACTION] id={} endpoint={} response=200 OK body={}",
                    transactionId,
                    endpoint,
                    response
            );
            return response;
        } catch (Exception exception) {
            log.error(
                    "[TRANSACTION] id={} endpoint={} response=error message={}",
                    transactionId,
                    endpoint,
                    exception.getMessage()
            );
            throw exception;
        }
    }

    private static String currentTransactionId() {
        String transactionId = MDC.get(TRANSACTION_ID_KEY);
        return transactionId == null || transactionId.isBlank() ? "n/a" : transactionId;
    }
}
