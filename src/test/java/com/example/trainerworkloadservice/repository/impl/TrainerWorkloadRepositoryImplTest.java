package com.example.trainerworkloadservice.repository.impl;

import com.example.trainerworkloadservice.model.TrainerWorkload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TrainerWorkloadRepositoryImplTest {

    private TrainerWorkloadRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new TrainerWorkloadRepositoryImpl();
    }

    @Test
    void saveAndFindByUsername() {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername("trainer.one");

        repository.save(workload);

        assertThat(repository.findByUsername("trainer.one")).isPresent();
        assertThat(repository.findByUsername("missing")).isEmpty();
    }
}
