package com.example.trainerworkloadservice.service.impl;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.enums.ActionType;
import com.example.trainerworkloadservice.exception.TrainerNotFoundException;
import com.example.trainerworkloadservice.exception.WorkloadOperationException;
import com.example.trainerworkloadservice.model.TrainerMonthSummary;
import com.example.trainerworkloadservice.model.TrainerWorkload;
import com.example.trainerworkloadservice.model.TrainerYearSummary;
import com.example.trainerworkloadservice.repository.TrainerWorkloadRepository;
import com.example.trainerworkloadservice.service.TrainerWorkloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {

    private final TrainerWorkloadRepository trainerWorkloadRepository;

    @Override
    public void addTrainerWorkload(TrainerWorkloadRequest request) {
        processWorkload(request, ActionType.ADD);
    }

    @Override
    public void deleteTrainerWorkload(TrainerWorkloadRequest request) {
        processWorkload(request, ActionType.DELETE);
    }

    @Override
    public MonthlyWorkloadResponse getMonthlyWorkload(String trainerUsername, int year, int month) {
        log.info(
                "[OPERATION] Getting monthly workload for trainer={}, year={}, month={}",
                trainerUsername,
                year,
                month
        );

        TrainerWorkload workload = trainerWorkloadRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> new TrainerNotFoundException(trainerUsername));

        int duration = workload.getYears().stream()
                .filter(yearSummary -> yearSummary.getYear().equals(year))
                .flatMap(yearSummary -> yearSummary.getMonths().stream())
                .filter(monthSummary -> monthSummary.getMonth().equals(month))
                .map(TrainerMonthSummary::getDuration)
                .findFirst()
                .orElse(0);

        log.info(
                "[OPERATION] Monthly workload for trainer={} is {} hours",
                trainerUsername,
                duration
        );

        return MonthlyWorkloadResponse.builder()
                .trainerUsername(workload.getTrainerUsername())
                .trainerFirstName(workload.getTrainerFirstName())
                .trainerLastName(workload.getTrainerLastName())
                .trainerStatus(workload.getTrainerStatus())
                .year(year)
                .month(month)
                .trainingSummaryDuration(duration)
                .build();
    }

    private void processWorkload(TrainerWorkloadRequest request, ActionType actionType) {
        log.info(
                "[OPERATION] {} workload for trainer={}, duration={}",
                actionType,
                request.getTrainerUsername(),
                request.getTrainingDuration()
        );

        TrainerWorkload workload = trainerWorkloadRepository.findByUsername(request.getTrainerUsername())
                .orElseGet(() -> createTrainerWorkload(request));

        workload.setTrainerFirstName(request.getTrainerFirstName());
        workload.setTrainerLastName(request.getTrainerLastName());
        workload.setTrainerStatus(request.getIsActive());

        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();

        TrainerYearSummary yearSummary = findOrCreateYear(workload, year);
        TrainerMonthSummary monthSummary = findOrCreateMonth(yearSummary, month);

        applyAction(actionType, request.getTrainingDuration(), monthSummary);

        trainerWorkloadRepository.save(workload);

        log.info("[OPERATION] Workload {} completed for trainer={}", actionType, request.getTrainerUsername());
    }

    private TrainerWorkload createTrainerWorkload(TrainerWorkloadRequest request) {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername(request.getTrainerUsername());
        return workload;
    }

    private TrainerYearSummary findOrCreateYear(TrainerWorkload workload, int year) {
        return workload.getYears().stream()
                .filter(yearSummary -> yearSummary.getYear().equals(year))
                .findFirst()
                .orElseGet(() -> {
                    TrainerYearSummary yearSummary = new TrainerYearSummary();
                    yearSummary.setYear(year);
                    workload.getYears().add(yearSummary);
                    return yearSummary;
                });
    }

    private TrainerMonthSummary findOrCreateMonth(TrainerYearSummary yearSummary, int month) {
        return yearSummary.getMonths().stream()
                .filter(monthSummary -> monthSummary.getMonth().equals(month))
                .findFirst()
                .orElseGet(() -> {
                    TrainerMonthSummary monthSummary = new TrainerMonthSummary();
                    monthSummary.setMonth(month);
                    monthSummary.setDuration(0);
                    yearSummary.getMonths().add(monthSummary);
                    return monthSummary;
                });
    }

    private void applyAction(ActionType actionType, int trainingDuration, TrainerMonthSummary monthSummary) {
        if (actionType == ActionType.ADD) {
            monthSummary.setDuration(monthSummary.getDuration() + trainingDuration);
            return;
        }

        if (monthSummary.getDuration() < trainingDuration) {
            throw new WorkloadOperationException(
                    "Cannot delete training: insufficient duration for month " + monthSummary.getMonth()
            );
        }

        monthSummary.setDuration(monthSummary.getDuration() - trainingDuration);
    }
}
