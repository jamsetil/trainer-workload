package com.example.trainerworkloadservice.repository;

import com.example.trainerworkloadservice.model.TrainerWorkload;

import java.util.Optional;

public interface TrainerWorkloadRepository {

    Optional<TrainerWorkload> findByUsername(String trainerUsername);

    TrainerWorkload save(TrainerWorkload trainerWorkload);
}
