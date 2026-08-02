package com.example.trainerworkloadservice.service;

import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.model.TrainerWorkload;

import java.util.List;

public interface TrainerWorkloadService {

    void addTrainerWorkload(TrainerWorkloadRequest request);

    void deleteTrainerWorkload(TrainerWorkloadRequest request);

    MonthlyWorkloadResponse getMonthlyWorkload(String trainerUsername, int year, int month);

    List<TrainerWorkload> findByTrainerName(String trainerFirstName, String trainerLastName);
}
