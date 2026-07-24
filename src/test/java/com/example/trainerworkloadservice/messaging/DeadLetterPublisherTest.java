package com.example.trainerworkloadservice.messaging;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.enums.ActionType;
import jakarta.jms.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DeadLetterPublisherTest {

    @Mock
    private JmsTemplate jmsTemplate;

    private DeadLetterPublisher deadLetterPublisher;

    @BeforeEach
    void setUp() {
        deadLetterPublisher = new DeadLetterPublisher(jmsTemplate);
        ReflectionTestUtils.setField(deadLetterPublisher, "deadLetterQueue", "trainer.workload.queue.dlq");
    }

    @Test
    void publishesPayloadToDlqWithReasonAndTransactionId() throws Exception {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("john.doe");
        request.setActionType(ActionType.ADD);
        request.setTrainingDate(LocalDate.of(2024, 6, 15));

        deadLetterPublisher.publish(request, "Required information missing", "tx-dlq");

        ArgumentCaptor<MessagePostProcessor> processorCaptor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(jmsTemplate).convertAndSend(
                eq("trainer.workload.queue.dlq"),
                eq(request),
                processorCaptor.capture()
        );

        Message message = mock(Message.class);
        processorCaptor.getValue().postProcessMessage(message);
        verify(message).setStringProperty("transactionId", "tx-dlq");
        verify(message).setStringProperty("dlqReason", "Required information missing");
        assertThat(request.getTrainerUsername()).isEqualTo("john.doe");
    }
}
