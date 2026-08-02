package com.example.trainerworkloadservice.repository;

import com.example.trainerworkloadservice.model.TrainerWorkload;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * Search and update trainer workload documents.
 * Note 1: search by first name + last name uses compound index trainer_name_idx.
 */
public interface TrainerWorkloadRepository extends MongoRepository<TrainerWorkload, String> {

    Optional<TrainerWorkload> findByTrainerUsername(String trainerUsername);

    List<TrainerWorkload> findByTrainerFirstNameAndTrainerLastName(
            String trainerFirstName,
            String trainerLastName
    );
}
