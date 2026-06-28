package com.example.trainerworkloadservice.logging;

import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

@Slf4j
public final class TransactionLogger {

    private TransactionLogger() {
    }

    public static void executeVoid(String endpoint, Object request, Runnable action) {
        log.info("[TRANSACTION] endpoint={} request={}", endpoint, request);
        try {
            action.run();
            log.info("[TRANSACTION] endpoint={} response=200 OK", endpoint);
        } catch (Exception exception) {
            log.error("[TRANSACTION] endpoint={} response=error message={}", endpoint, exception.getMessage());
            throw exception;
        }
    }

    public static <T> T execute(String endpoint, Object request, Supplier<T> action) {
        log.info("[TRANSACTION] endpoint={} request={}", endpoint, request);
        try {
            T response = action.get();
            log.info("[TRANSACTION] endpoint={} response=200 OK body={}", endpoint, response);
            return response;
        } catch (Exception exception) {
            log.error("[TRANSACTION] endpoint={} response=error message={}", endpoint, exception.getMessage());
            throw exception;
        }
    }
}
