package com.example.trainerworkloadservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!docker")
@RequiredArgsConstructor
public class DeadLetterPublisher {

    private final JmsTemplate jmsTemplate;

    @Value("${app.messaging.trainer-workload-dlq}")
    private String deadLetterQueue;

    public void publish(Object payload, String reason, String transactionId) {
        log.warn(
                "[OPERATION] Sending invalid workload message to DLQ reason={} transactionId={}",
                reason,
                transactionId
        );

        jmsTemplate.convertAndSend(deadLetterQueue, payload, message -> {
            message.setStringProperty("transactionId", transactionId);
            message.setStringProperty("dlqReason", reason);
            return message;
        });
    }
}
