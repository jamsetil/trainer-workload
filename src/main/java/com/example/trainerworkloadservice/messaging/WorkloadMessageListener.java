package com.example.trainerworkloadservice.messaging;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.enums.ActionType;
import com.example.trainerworkloadservice.exception.InvalidWorkloadMessageException;
import com.example.trainerworkloadservice.service.TrainerWorkloadService;
import jakarta.jms.Message;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@Profile("!docker")
@RequiredArgsConstructor
public class WorkloadMessageListener {

    public static final String TRANSACTION_ID_PROPERTY = "transactionId";

    private final TrainerWorkloadService trainerWorkloadService;
    private final DeadLetterPublisher deadLetterPublisher;
    private final Validator validator;

    @JmsListener(destination = "${app.messaging.trainer-workload-queue}")
    public void onWorkloadMessage(TrainerWorkloadRequest request, Message message) {
        String transactionId = resolveTransactionId(message);
        MDC.put(TRANSACTION_ID_PROPERTY, transactionId);

        try {
            log.info(
                    "[TRANSACTION] endpoint=JMS trainer.workload.queue request={} transactionId={}",
                    request,
                    transactionId
            );

            validateMessage(request);
            processMessage(request);

            log.info(
                    "[TRANSACTION] endpoint=JMS trainer.workload.queue response=processed transactionId={}",
                    transactionId
            );
        } catch (InvalidWorkloadMessageException exception) {
            log.warn(
                    "[TRANSACTION] endpoint=JMS trainer.workload.queue response=invalid message={}",
                    exception.getMessage()
            );
            deadLetterPublisher.publish(
                    request != null ? request : "unreadable-payload",
                    exception.getMessage(),
                    transactionId
            );
        } catch (Exception exception) {
            log.error(
                    "[TRANSACTION] endpoint=JMS trainer.workload.queue response=error message={}",
                    exception.getMessage()
            );
            throw exception;
        } finally {
            MDC.remove(TRANSACTION_ID_PROPERTY);
        }
    }

    private void processMessage(TrainerWorkloadRequest request) {
        if (request.getActionType() == ActionType.ADD) {
            trainerWorkloadService.addTrainerWorkload(request);
            return;
        }

        trainerWorkloadService.deleteTrainerWorkload(request);
    }

    private void validateMessage(TrainerWorkloadRequest request) {
        if (request == null) {
            throw new InvalidWorkloadMessageException("Workload message body is missing");
        }

        if (request.getActionType() == null) {
            throw new InvalidWorkloadMessageException("Required information missing: actionType");
        }

        Set<ConstraintViolation<TrainerWorkloadRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String details = violations.stream()
                    .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                    .collect(Collectors.joining("; "));
            throw new InvalidWorkloadMessageException("Required information missing: " + details);
        }
    }

    private String resolveTransactionId(Message message) {
        try {
            String transactionId = message.getStringProperty(TRANSACTION_ID_PROPERTY);
            if (transactionId != null && !transactionId.isBlank()) {
                return transactionId;
            }
        } catch (Exception exception) {
            log.debug("Could not read transactionId from JMS message", exception);
        }
        return UUID.randomUUID().toString();
    }
}
