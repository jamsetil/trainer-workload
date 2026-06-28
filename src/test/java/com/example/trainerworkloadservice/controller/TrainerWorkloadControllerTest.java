package com.example.trainerworkloadservice.controller;

import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.exception.GlobalExceptionHandler;
import com.example.trainerworkloadservice.exception.TrainerNotFoundException;
import com.example.trainerworkloadservice.service.TrainerWorkloadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadControllerTest {

    @Mock
    private TrainerWorkloadService trainerWorkloadService;

    @InjectMocks
    private TrainerWorkloadController trainerWorkloadController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(trainerWorkloadController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    void addTrainerWorkloadReturnsOk() throws Exception {
        doNothing().when(trainerWorkloadService).addTrainerWorkload(any(TrainerWorkloadRequest.class));

        mockMvc.perform(post("/api/v1/trainer-workloads")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk());
    }

    @Test
    void deleteTrainerWorkloadReturnsOk() throws Exception {
        doNothing().when(trainerWorkloadService).deleteTrainerWorkload(any(TrainerWorkloadRequest.class));

        mockMvc.perform(delete("/api/v1/trainer-workloads")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk());
    }

    @Test
    void getMonthlyWorkloadReturnsOk() throws Exception {
        when(trainerWorkloadService.getMonthlyWorkload(eq("john.doe"), eq(2024), eq(6)))
                .thenReturn(MonthlyWorkloadResponse.builder()
                        .trainerUsername("john.doe")
                        .year(2024)
                        .month(6)
                        .trainingSummaryDuration(120)
                        .build());

        mockMvc.perform(get("/api/v1/trainer-workloads/john.doe")
                        .header("Authorization", "Bearer test-token")
                        .param("year", "2024")
                        .param("month", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainingSummaryDuration").value(120));
    }

    @Test
    void getMonthlyWorkloadReturnsNotFound() throws Exception {
        doThrow(new TrainerNotFoundException("john.doe"))
                .when(trainerWorkloadService)
                .getMonthlyWorkload(eq("john.doe"), eq(2024), eq(6));

        mockMvc.perform(get("/api/v1/trainer-workloads/john.doe")
                        .header("Authorization", "Bearer test-token")
                        .param("year", "2024")
                        .param("month", "6"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trainer not found: john.doe"));
    }

    @Test
    void addTrainerWorkloadValidationFails() throws Exception {
        TrainerWorkloadRequest request = validRequest();
        request.setTrainerUsername("");

        mockMvc.perform(post("/api/v1/trainer-workloads")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    private TrainerWorkloadRequest validRequest() {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("john.doe");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.of(2024, 6, 15));
        request.setTrainingDuration(120);
        return request;
    }
}
