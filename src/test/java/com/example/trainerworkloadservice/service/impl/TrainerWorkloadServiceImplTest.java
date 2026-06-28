package com.example.trainerworkloadservice.service.impl;

import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.exception.TrainerNotFoundException;
import com.example.trainerworkloadservice.exception.WorkloadOperationException;
import com.example.trainerworkloadservice.repository.impl.TrainerWorkloadRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrainerWorkloadServiceImplTest {

    private TrainerWorkloadServiceImpl trainerWorkloadService;

    @BeforeEach
    void setUp() {
        trainerWorkloadService = new TrainerWorkloadServiceImpl(new TrainerWorkloadRepositoryImpl());
    }

    @Test
    void addTrainerWorkloadIncreasesMonthlyDuration() {
        trainerWorkloadService.addTrainerWorkload(createRequest(120));

        MonthlyWorkloadResponse response = trainerWorkloadService.getMonthlyWorkload("john.doe", 2024, 6);

        assertThat(response.getTrainingSummaryDuration()).isEqualTo(120);
        assertThat(response.getTrainerFirstName()).isEqualTo("John");
    }

    @Test
    void deleteTrainerWorkloadDecreasesMonthlyDuration() {
        trainerWorkloadService.addTrainerWorkload(createRequest(120));
        trainerWorkloadService.deleteTrainerWorkload(createRequest(60));

        MonthlyWorkloadResponse response = trainerWorkloadService.getMonthlyWorkload("john.doe", 2024, 6);

        assertThat(response.getTrainingSummaryDuration()).isEqualTo(60);
    }

    @Test
    void deleteTrainerWorkloadFailsWhenDurationInsufficient() {
        trainerWorkloadService.addTrainerWorkload(createRequest(60));

        assertThatThrownBy(() -> trainerWorkloadService.deleteTrainerWorkload(createRequest(120)))
                .isInstanceOf(WorkloadOperationException.class);
    }

    @Test
    void getMonthlyWorkloadReturnsZeroWhenMonthHasNoTrainings() {
        trainerWorkloadService.addTrainerWorkload(createRequest(120));

        MonthlyWorkloadResponse response = trainerWorkloadService.getMonthlyWorkload("john.doe", 2024, 7);

        assertThat(response.getTrainingSummaryDuration()).isZero();
    }

    @Test
    void getMonthlyWorkloadThrowsWhenTrainerNotFound() {
        assertThatThrownBy(() -> trainerWorkloadService.getMonthlyWorkload("missing.user", 2024, 6))
                .isInstanceOf(TrainerNotFoundException.class);
    }

    private TrainerWorkloadRequest createRequest(int duration) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("john.doe");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.of(2024, 6, 15));
        request.setTrainingDuration(duration);
        return request;
    }
}
