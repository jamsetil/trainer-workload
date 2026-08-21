package com.example.trainerworkloadservice.cucumber.integration;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.enums.ActionType;
import com.example.trainerworkloadservice.model.TrainerMonthSummary;
import com.example.trainerworkloadservice.model.TrainerWorkload;
import com.example.trainerworkloadservice.model.TrainerYearSummary;
import com.example.trainerworkloadservice.repository.TrainerWorkloadRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;

import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class WorkloadIntegrationSteps {

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TrainerWorkloadRepository trainerWorkloadRepository;

    @Value("${app.messaging.trainer-workload-queue}")
    private String workloadQueue;

    @Value("${app.messaging.trainer-workload-dlq}")
    private String deadLetterQueue;

    @Given("a gym-crm ADD workload message is published for username {string} firstName {string} lastName {string} duration {int} on date {string}")
    public void publishGymCrmAddMessage(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date
    ) {
        publishGymCrmMessage(username, firstName, lastName, duration, date, ActionType.ADD);
    }

    @When("a gym-crm DELETE workload message is published for username {string} firstName {string} lastName {string} duration {int} on date {string}")
    public void publishGymCrmDeleteMessage(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date
    ) {
        publishGymCrmMessage(username, firstName, lastName, duration, date, ActionType.DELETE);
    }

    @When("an invalid gym-crm workload message is published for username {string}")
    public void publishInvalidGymCrmMessage(String username) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername(username);
        publishAsGymCrmType(request);
    }

    @When("a gym-crm workload message without actionType is published for username {string}")
    public void publishWithoutActionType(String username) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername(username);
        request.setTrainerFirstName("No");
        request.setTrainerLastName("Action");
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.of(2024, 5, 1));
        request.setTrainingDuration(30);
        request.setActionType(null);
        publishAsGymCrmType(request);
    }

    @Then("MongoDB should contain trainer {string} with duration {int} for year {int} month {int}")
    public void mongoShouldContainTrainerDuration(String username, int duration, int year, int month) {
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            Optional<TrainerWorkload> workload = trainerWorkloadRepository.findByTrainerUsername(username);
            assertThat(workload).isPresent();
            Integer actual = findDuration(workload.get(), year, month);
            assertThat(actual).isEqualTo(duration);
        });
    }

    @Then("MongoDB should not contain trainer {string}")
    public void mongoShouldNotContainTrainer(String username) {
        await().pollDelay(500, TimeUnit.MILLISECONDS)
                .atMost(3, TimeUnit.SECONDS)
                .untilAsserted(() -> assertThat(trainerWorkloadRepository.findByTrainerUsername(username)).isEmpty());
    }

    @Then("a dead-letter message should be available for the invalid workload")
    public void deadLetterMessageShouldBeAvailable() {
        jmsTemplate.setReceiveTimeout(5000);
        Object payload = jmsTemplate.receiveAndConvert(deadLetterQueue);
        assertThat(payload).isNotNull();
    }

    private void publishGymCrmMessage(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date,
            ActionType actionType
    ) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername(username);
        request.setTrainerFirstName(firstName);
        request.setTrainerLastName(lastName);
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.parse(date));
        request.setTrainingDuration(duration);
        request.setActionType(actionType);
        publishAsGymCrmType(request);
    }

    private void publishAsGymCrmType(TrainerWorkloadRequest request) {
        jmsTemplate.send(workloadQueue, session -> {
            try {
                TextMessage message = session.createTextMessage(objectMapper.writeValueAsString(request));
                message.setStringProperty("_type", "org.example.dto.request.TrainerWorkloadRequest");
                message.setStringProperty("transactionId", "cucumber-integration-tx");
                return message;
            } catch (Exception exception) {
                throw new IllegalStateException("Failed to publish gym-crm shaped message", exception);
            }
        });
    }

    private Integer findDuration(TrainerWorkload workload, int year, int month) {
        for (TrainerYearSummary yearSummary : workload.getYears()) {
            if (yearSummary.getYear() != null && yearSummary.getYear() == year) {
                for (TrainerMonthSummary monthSummary : yearSummary.getMonths()) {
                    if (monthSummary.getMonth() != null && monthSummary.getMonth() == month) {
                        return monthSummary.getTrainingSummaryDuration();
                    }
                }
            }
        }
        return null;
    }
}
