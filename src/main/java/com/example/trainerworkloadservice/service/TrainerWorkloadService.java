package com.example.trainerworkloadservice.service;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;

public interface TrainerWorkloadService {

    void addTrainerWorkload(TrainerWorkloadRequest request);

    void deleteTrainerWorkload(TrainerWorkloadRequest request);

    MonthlyWorkloadResponse getMonthlyWorkload(String trainerUsername, int year, int month);
}
