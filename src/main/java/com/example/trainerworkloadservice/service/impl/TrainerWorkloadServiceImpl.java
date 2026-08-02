package com.example.trainerworkloadservice.service.impl;

import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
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

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {

    private final TrainerWorkloadRepository trainerWorkloadRepository;

    /**
     * Step 3 — process incoming training event (ADD):
     * a) extract trainer by username
     * b) if missing, create year/month from training date and set duration
     * c) if found, locate training summary duration for that year/month
     * d) newDuration = existingDuration + trainingDuration
     * e) save document in MongoDB
     */
    @Override
    public void addTrainerWorkload(TrainerWorkloadRequest request) {
        log.info(
                "[OPERATION] Processing ADD event for trainer={}, trainingDuration={}",
                request.getTrainerUsername(),
                request.getTrainingDuration()
        );

        // Step 3.a — extract trainer record by username
        Optional<TrainerWorkload> existingWorkload = trainerWorkloadRepository
                .findByTrainerUsername(request.getTrainerUsername());

        TrainerWorkload workload;
        if (existingWorkload.isEmpty()) {
            // Step 3.b — create new document with year/month from training date
            workload = createNewTrainerWorkload(request);
            log.info(
                    "[OPERATION] Trainer document not found. Created new record for username={}",
                    request.getTrainerUsername()
            );
        } else {
            // Step 3.c — trainer found; use existing profile
            workload = existingWorkload.get();
            updateTrainerProfile(workload, request);
            log.info(
                    "[OPERATION] Trainer document found for username={}",
                    request.getTrainerUsername()
            );
        }

        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();

        TrainerYearSummary yearSummary = findOrCreateYear(workload, year);
        TrainerMonthSummary monthSummary = findOrCreateMonth(yearSummary, month);

        // Step 3.d — trainingSummaryDuration = existing + trainingDuration
        int existingDuration = monthSummary.getTrainingSummaryDuration();
        int updatedDuration = existingDuration + request.getTrainingDuration();
        monthSummary.setTrainingSummaryDuration(updatedDuration);

        log.info(
                "[OPERATION] Updated trainingSummaryDuration year={}, month={}, old={}, added={}, new={}",
                year,
                month,
                existingDuration,
                request.getTrainingDuration(),
                updatedDuration
        );

        // Step 3.e — save in MongoDB
        trainerWorkloadRepository.save(workload);
        log.info("[OPERATION] Trainer workload saved in MongoDB for={}", request.getTrainerUsername());
    }

    @Override
    public void deleteTrainerWorkload(TrainerWorkloadRequest request) {
        log.info(
                "[OPERATION] Processing DELETE event for trainer={}, trainingDuration={}",
                request.getTrainerUsername(),
                request.getTrainingDuration()
        );

        TrainerWorkload workload = trainerWorkloadRepository
                .findByTrainerUsername(request.getTrainerUsername())
                .orElseGet(() -> createEmptyTrainerWorkload(request));

        updateTrainerProfile(workload, request);

        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();

        TrainerYearSummary yearSummary = findOrCreateYear(workload, year);
        TrainerMonthSummary monthSummary = findOrCreateMonth(yearSummary, month);

        if (monthSummary.getTrainingSummaryDuration() < request.getTrainingDuration()) {
            throw new WorkloadOperationException(
                    "Cannot delete training: insufficient duration for month " + month
            );
        }

        monthSummary.setTrainingSummaryDuration(
                monthSummary.getTrainingSummaryDuration() - request.getTrainingDuration()
        );

        trainerWorkloadRepository.save(workload);
        log.info("[OPERATION] Trainer workload DELETE saved in MongoDB for={}", request.getTrainerUsername());
    }

    @Override
    public MonthlyWorkloadResponse getMonthlyWorkload(String trainerUsername, int year, int month) {
        log.info(
                "[OPERATION] Getting monthly workload for trainer={}, year={}, month={}",
                trainerUsername,
                year,
                month
        );

        TrainerWorkload workload = trainerWorkloadRepository.findByTrainerUsername(trainerUsername)
                .orElseThrow(() -> new TrainerNotFoundException(trainerUsername));

        int duration = workload.getYears().stream()
                .filter(yearSummary -> yearSummary.getYear().equals(year))
                .flatMap(yearSummary -> yearSummary.getMonths().stream())
                .filter(monthSummary -> monthSummary.getMonth().equals(month))
                .map(TrainerMonthSummary::getTrainingSummaryDuration)
                .findFirst()
                .orElse(0);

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

    @Override
    public List<TrainerWorkload> findByTrainerName(String trainerFirstName, String trainerLastName) {
        log.info(
                "[OPERATION] Searching trainers by firstName={}, lastName={}",
                trainerFirstName,
                trainerLastName
        );

        List<TrainerWorkload> trainers = trainerWorkloadRepository
                .findByTrainerFirstNameAndTrainerLastName(trainerFirstName, trainerLastName);

        log.info(
                "[OPERATION] Found {} trainers for firstName={}, lastName={}",
                trainers.size(),
                trainerFirstName,
                trainerLastName
        );
        return trainers;
    }

    private TrainerWorkload createNewTrainerWorkload(TrainerWorkloadRequest request) {
        TrainerWorkload workload = createEmptyTrainerWorkload(request);

        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();

        TrainerYearSummary yearSummary = new TrainerYearSummary();
        yearSummary.setYear(year);

        TrainerMonthSummary monthSummary = new TrainerMonthSummary();
        monthSummary.setMonth(month);
        monthSummary.setTrainingSummaryDuration(0);

        yearSummary.getMonths().add(monthSummary);
        workload.getYears().add(yearSummary);

        return workload;
    }

    private TrainerWorkload createEmptyTrainerWorkload(TrainerWorkloadRequest request) {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername(request.getTrainerUsername());
        updateTrainerProfile(workload, request);
        return workload;
    }

    private void updateTrainerProfile(TrainerWorkload workload, TrainerWorkloadRequest request) {
        workload.setTrainerFirstName(request.getTrainerFirstName());
        workload.setTrainerLastName(request.getTrainerLastName());
        workload.setTrainerStatus(request.getIsActive());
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
                    monthSummary.setTrainingSummaryDuration(0);
                    yearSummary.getMonths().add(monthSummary);
                    return monthSummary;
                });
    }
}
