package com.example.trainerworkloadservice.repository.impl;

import com.example.trainerworkloadservice.model.TrainerWorkload;
import com.example.trainerworkloadservice.repository.TrainerWorkloadRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TrainerWorkloadRepositoryImpl implements TrainerWorkloadRepository {
    private final Map<String, TrainerWorkload> storage = new ConcurrentHashMap<>();
    @Override
    public Optional<TrainerWorkload> findByUsername(String trainerUsername) {
        return Optional.ofNullable(storage.get(trainerUsername));
    }
    @Override
    public TrainerWorkload save(TrainerWorkload trainerWorkload) {
        storage.put(trainerWorkload.getTrainerUsername(), trainerWorkload);
        return trainerWorkload;
    }
}
