package com.example.trainerworkloadservice.cucumber.component;

import com.example.trainerworkloadservice.cucumber.CucumberWorld;
import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.util.JwtUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class WorkloadComponentSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CucumberWorld world;

    @Given("a valid JWT token for user {string}")
    public void aValidJwtTokenForUser(String username) {
        world.setJwtToken(jwtUtil.generateToken(username));
    }

    @When("I add trainer workload for username {string} firstName {string} lastName {string} duration {int} on date {string}")
    public void iAddTrainerWorkload(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date
    ) throws Exception {
        performAdd(username, firstName, lastName, duration, date, world.getJwtToken());
    }

    @When("I add trainer workload with blank username")
    public void iAddTrainerWorkloadWithBlankUsername() throws Exception {
        performAdd(" ", "John", "Doe", 60, "2024-06-15", world.getJwtToken());
    }

    @When("I delete trainer workload for username {string} firstName {string} lastName {string} duration {int} on date {string}")
    public void iDeleteTrainerWorkload(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date
    ) throws Exception {
        TrainerWorkloadRequest request = buildRequest(username, firstName, lastName, duration, date);
        MvcResult result = mockMvc.perform(delete("/api/v1/trainer-workloads")
                        .header("Authorization", "Bearer " + world.getJwtToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
        world.setLastMvcResult(result);
    }

    @When("I get monthly workload for username {string} year {int} month {int}")
    public void iGetMonthlyWorkload(String username, int year, int month) throws Exception {
        performGetMonthly(username, year, month, world.getJwtToken());
    }

    @When("I get monthly workload for username {string} year {int} month {int} without authentication")
    public void iGetMonthlyWorkloadWithoutAuthentication(String username, int year, int month) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/trainer-workloads/{username}", username)
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month)))
                .andReturn();
        world.setLastMvcResult(result);
    }

    @When("I get monthly workload for username {string} year {int} month {int} with bearer token {string}")
    public void iGetMonthlyWorkloadWithBearerToken(String username, int year, int month, String token)
            throws Exception {
        performGetMonthly(username, year, month, token);
    }

    @When("I search trainers by firstName {string} and lastName {string}")
    public void iSearchTrainersByName(String firstName, String lastName) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/trainer-workloads")
                        .header("Authorization", "Bearer " + world.getJwtToken())
                        .param("firstName", firstName)
                        .param("lastName", lastName))
                .andReturn();
        world.setLastMvcResult(result);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(world.getLastMvcResult().getResponse().getStatus()).isEqualTo(status);
    }

    @Then("the monthly training summary duration should be {int}")
    public void theMonthlyTrainingSummaryDurationShouldBe(int duration) throws Exception {
        JsonNode body = objectMapper.readTree(world.getLastResponseBody());
        assertThat(body.get("trainingSummaryDuration").asInt()).isEqualTo(duration);
    }

    @Then("the search result should contain username {string}")
    public void theSearchResultShouldContainUsername(String username) throws Exception {
        JsonNode body = objectMapper.readTree(world.getLastResponseBody());
        assertThat(body.isArray()).isTrue();
        boolean found = false;
        for (JsonNode node : body) {
            if (username.equals(node.get("trainerUsername").asText())) {
                found = true;
                break;
            }
        }
        assertThat(found).isTrue();
    }

    @Then("the search result should be empty")
    public void theSearchResultShouldBeEmpty() throws Exception {
        JsonNode body = objectMapper.readTree(world.getLastResponseBody());
        assertThat(body.isArray()).isTrue();
        assertThat(body).isEmpty();
    }

    private void performAdd(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date,
            String token
    ) throws Exception {
        TrainerWorkloadRequest request = buildRequest(username, firstName, lastName, duration, date);
        MvcResult result = mockMvc.perform(post("/api/v1/trainer-workloads")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
        world.setLastMvcResult(result);
    }

    private void performGetMonthly(String username, int year, int month, String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/trainer-workloads/{username}", username)
                        .header("Authorization", "Bearer " + token)
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month)))
                .andReturn();
        world.setLastMvcResult(result);
    }

    private TrainerWorkloadRequest buildRequest(
            String username,
            String firstName,
            String lastName,
            int duration,
            String date
    ) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername(username);
        request.setTrainerFirstName(firstName);
        request.setTrainerLastName(lastName);
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.parse(date));
        request.setTrainingDuration(duration);
        return request;
    }
}
