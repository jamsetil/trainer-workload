package com.example.trainerworkloadservice.messaging;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.enums.ActionType;
import com.example.trainerworkloadservice.exception.InvalidWorkloadMessageException;
import com.example.trainerworkloadservice.service.TrainerWorkloadService;
import jakarta.jms.Message;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadMessageListenerTest {

    @Mock
    private TrainerWorkloadService trainerWorkloadService;

    @Mock
    private DeadLetterPublisher deadLetterPublisher;

    private WorkloadMessageListener listener;

    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        listener = new WorkloadMessageListener(trainerWorkloadService, deadLetterPublisher, validator);
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void processesAddMessage() throws Exception {
        TrainerWorkloadRequest request = validRequest(ActionType.ADD);
        Message message = mock(Message.class);
        when(message.getStringProperty("transactionId")).thenReturn("tx-1");

        listener.onWorkloadMessage(request, message);

        verify(trainerWorkloadService).addTrainerWorkload(request);
        verify(deadLetterPublisher, never()).publish(any(), any(), any());
    }

    @Test
    void processesDeleteMessage() throws Exception {
        TrainerWorkloadRequest request = validRequest(ActionType.DELETE);
        Message message = mock(Message.class);
        when(message.getStringProperty("transactionId")).thenReturn("tx-2");

        listener.onWorkloadMessage(request, message);

        verify(trainerWorkloadService).deleteTrainerWorkload(request);
    }

    @Test
    void sendsInvalidMessageToDlqWhenRequiredFieldsMissing() throws Exception {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setActionType(ActionType.ADD);
        Message message = mock(Message.class);
        when(message.getStringProperty("transactionId")).thenReturn("tx-3");

        listener.onWorkloadMessage(request, message);

        ArgumentCaptor<String> reasonCaptor = ArgumentCaptor.forClass(String.class);
        verify(deadLetterPublisher).publish(eq(request), reasonCaptor.capture(), eq("tx-3"));
        assertThat(reasonCaptor.getValue()).contains("Required information missing");
        verify(trainerWorkloadService, never()).addTrainerWorkload(any());
    }

    @Test
    void sendsInvalidMessageToDlqWhenActionTypeMissing() throws Exception {
        TrainerWorkloadRequest request = validRequest(null);
        Message message = mock(Message.class);
        when(message.getStringProperty("transactionId")).thenReturn("tx-4");

        listener.onWorkloadMessage(request, message);

        verify(deadLetterPublisher).publish(eq(request), any(), eq("tx-4"));
        verify(trainerWorkloadService, never()).addTrainerWorkload(any());
        verify(trainerWorkloadService, never()).deleteTrainerWorkload(any());
    }

    @Test
    void rethrowsUnexpectedProcessingErrors() throws Exception {
        TrainerWorkloadRequest request = validRequest(ActionType.ADD);
        Message message = mock(Message.class);
        when(message.getStringProperty("transactionId")).thenReturn("tx-5");
        doThrow(new IllegalStateException("boom")).when(trainerWorkloadService).addTrainerWorkload(request);

        assertThatThrownBy(() -> listener.onWorkloadMessage(request, message))
                .isInstanceOf(IllegalStateException.class);
    }

    private TrainerWorkloadRequest validRequest(ActionType actionType) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("john.doe");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.of(2024, 6, 15));
        request.setTrainingDuration(120);
        request.setActionType(actionType);
        return request;
    }
}
