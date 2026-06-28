package com.example.trainerworkloadservice.logging;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionIdFilterTest {

    private final TransactionIdFilter filter = new TransactionIdFilter();

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void generatesTransactionIdWhenHeaderMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/trainer-workloads");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (FilterChain) (req, res) -> {
            assertThat(MDC.get("transactionId")).isNotBlank();
        });

        assertThat(response.getHeader(TransactionIdFilter.TRANSACTION_ID_HEADER)).isNotBlank();
    }

    @Test
    void reusesIncomingTransactionId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/trainer-workloads");
        request.addHeader(TransactionIdFilter.TRANSACTION_ID_HEADER, "existing-id");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (FilterChain) (req, res) -> {
            assertThat(MDC.get("transactionId")).isEqualTo("existing-id");
        });

        assertThat(response.getHeader(TransactionIdFilter.TRANSACTION_ID_HEADER)).isEqualTo("existing-id");
    }
}
