package com.example.trainerworkloadservice.service.impl;

import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.exception.TrainerNotFoundException;
import com.example.trainerworkloadservice.exception.WorkloadOperationException;
import com.example.trainerworkloadservice.model.TrainerMonthSummary;
import com.example.trainerworkloadservice.model.TrainerWorkload;
import com.example.trainerworkloadservice.model.TrainerYearSummary;
import com.example.trainerworkloadservice.repository.TrainerWorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadServiceImplTest {

    @Mock
    private TrainerWorkloadRepository trainerWorkloadRepository;

    private TrainerWorkloadServiceImpl trainerWorkloadService;

    @BeforeEach
    void setUp() {
        trainerWorkloadService = new TrainerWorkloadServiceImpl(trainerWorkloadRepository);
    }

    @Test
    void addTrainerWorkloadIncreasesMonthlyDuration() {
        when(trainerWorkloadRepository.findByTrainerUsername("john.doe")).thenReturn(Optional.empty());
        when(trainerWorkloadRepository.save(any(TrainerWorkload.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        trainerWorkloadService.addTrainerWorkload(createRequest(120));

        ArgumentCaptor<TrainerWorkload> captor = ArgumentCaptor.forClass(TrainerWorkload.class);
        verify(trainerWorkloadRepository).save(captor.capture());
        assertThat(captor.getValue().getYears().get(0).getMonths().get(0).getTrainingSummaryDuration())
                .isEqualTo(120);
    }

    @Test
    void addTrainerWorkloadUpdatesExistingMonthUsingAddFormula() {
        when(trainerWorkloadRepository.findByTrainerUsername("john.doe"))
                .thenReturn(Optional.of(existingWorkload(60)));
        when(trainerWorkloadRepository.save(any(TrainerWorkload.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        trainerWorkloadService.addTrainerWorkload(createRequest(40));

        ArgumentCaptor<TrainerWorkload> captor = ArgumentCaptor.forClass(TrainerWorkload.class);
        verify(trainerWorkloadRepository).save(captor.capture());
        // Step 3.d: 60 + 40 = 100
        assertThat(captor.getValue().getYears().get(0).getMonths().get(0).getTrainingSummaryDuration())
                .isEqualTo(100);
    }

    @Test
    void deleteTrainerWorkloadDecreasesMonthlyDuration() {
        when(trainerWorkloadRepository.findByTrainerUsername("john.doe"))
                .thenReturn(Optional.of(existingWorkload(120)));
        when(trainerWorkloadRepository.save(any(TrainerWorkload.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        trainerWorkloadService.deleteTrainerWorkload(createRequest(60));

        ArgumentCaptor<TrainerWorkload> captor = ArgumentCaptor.forClass(TrainerWorkload.class);
        verify(trainerWorkloadRepository).save(captor.capture());
        assertThat(captor.getValue().getYears().get(0).getMonths().get(0).getTrainingSummaryDuration())
                .isEqualTo(60);
    }

    @Test
    void deleteTrainerWorkloadFailsWhenDurationInsufficient() {
        when(trainerWorkloadRepository.findByTrainerUsername("john.doe"))
                .thenReturn(Optional.of(existingWorkload(60)));

        assertThatThrownBy(() -> trainerWorkloadService.deleteTrainerWorkload(createRequest(120)))
                .isInstanceOf(WorkloadOperationException.class);
    }

    @Test
    void deleteTrainerWorkloadThrowsWhenTrainerNotFound() {
        when(trainerWorkloadRepository.findByTrainerUsername("john.doe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerWorkloadService.deleteTrainerWorkload(createRequest(60)))
                .isInstanceOf(TrainerNotFoundException.class)
                .hasMessageContaining("john.doe");
    }

    @Test
    void getMonthlyWorkloadReturnsZeroWhenMonthHasNoTrainings() {
        when(trainerWorkloadRepository.findByTrainerUsername("john.doe"))
                .thenReturn(Optional.of(existingWorkload(120)));

        MonthlyWorkloadResponse response = trainerWorkloadService.getMonthlyWorkload("john.doe", 2024, 7);

        assertThat(response.getTrainingSummaryDuration()).isZero();
    }

    @Test
    void getMonthlyWorkloadThrowsWhenTrainerNotFound() {
        when(trainerWorkloadRepository.findByTrainerUsername("missing.user")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerWorkloadService.getMonthlyWorkload("missing.user", 2024, 6))
                .isInstanceOf(TrainerNotFoundException.class);
    }

    @Test
    void findByTrainerNameReturnsMatchingTrainers() {
        when(trainerWorkloadRepository.findByTrainerFirstNameAndTrainerLastName("John", "Doe"))
                .thenReturn(List.of(existingWorkload(120)));

        List<TrainerWorkload> result = trainerWorkloadService.findByTrainerName("John", "Doe");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTrainerUsername()).isEqualTo("john.doe");
        assertThat(result.get(0).getTrainerStatus()).isTrue();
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

    private TrainerWorkload existingWorkload(int duration) {
        TrainerMonthSummary monthSummary = new TrainerMonthSummary();
        monthSummary.setMonth(6);
        monthSummary.setTrainingSummaryDuration(duration);

        TrainerYearSummary yearSummary = new TrainerYearSummary();
        yearSummary.setYear(2024);
        yearSummary.setMonths(new ArrayList<>());
        yearSummary.getMonths().add(monthSummary);

        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername("john.doe");
        workload.setTrainerFirstName("John");
        workload.setTrainerLastName("Doe");
        workload.setTrainerStatus(true);
        workload.setYears(new ArrayList<>());
        workload.getYears().add(yearSummary);
        return workload;
    }
}
