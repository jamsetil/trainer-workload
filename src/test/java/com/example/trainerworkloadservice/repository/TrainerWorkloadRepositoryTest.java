package com.example.trainerworkloadservice.repository;

import com.example.trainerworkloadservice.model.TrainerMonthSummary;
import com.example.trainerworkloadservice.model.TrainerWorkload;
import com.example.trainerworkloadservice.model.TrainerYearSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
class TrainerWorkloadRepositoryTest {

    @Autowired
    private TrainerWorkloadRepository trainerWorkloadRepository;

    @BeforeEach
    void cleanDatabase() {
        trainerWorkloadRepository.deleteAll();
    }

    @Test
    void findByTrainerUsernameReturnsSavedDocument() {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername("john.doe");
        workload.setTrainerFirstName("John");
        workload.setTrainerLastName("Doe");
        workload.setTrainerStatus(true);

        TrainerMonthSummary monthSummary = new TrainerMonthSummary();
        monthSummary.setMonth(6);
        monthSummary.setTrainingSummaryDuration(120);

        TrainerYearSummary yearSummary = new TrainerYearSummary();
        yearSummary.setYear(2024);
        yearSummary.setMonths(new ArrayList<>());
        yearSummary.getMonths().add(monthSummary);

        workload.setYears(new ArrayList<>());
        workload.getYears().add(yearSummary);

        trainerWorkloadRepository.save(workload);

        Optional<TrainerWorkload> found = trainerWorkloadRepository.findByTrainerUsername("john.doe");

        assertThat(found).isPresent();
        assertThat(found.get().getTrainerFirstName()).isEqualTo("John");
        assertThat(found.get().getYears().get(0).getMonths().get(0).getTrainingSummaryDuration())
                .isEqualTo(120);
    }

    @Test
    void saveUpdatesExistingDocumentByUsername() {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername("jane.doe");
        workload.setTrainerFirstName("Jane");
        workload.setTrainerLastName("Doe");
        workload.setTrainerStatus(true);
        workload.setYears(new ArrayList<>());
        TrainerWorkload saved = trainerWorkloadRepository.save(workload);

        saved.setTrainerFirstName("Janet");
        trainerWorkloadRepository.save(saved);

        Optional<TrainerWorkload> found = trainerWorkloadRepository.findByTrainerUsername("jane.doe");
        assertThat(found).isPresent();
        assertThat(found.get().getTrainerFirstName()).isEqualTo("Janet");
        assertThat(found.get().getId()).isEqualTo(saved.getId());
    }

    @Test
    void findByTrainerUsernameReturnsEmptyWhenMissing() {
        assertThat(trainerWorkloadRepository.findByTrainerUsername("missing.user")).isEmpty();
    }

    @Test
    void findByTrainerFirstNameAndTrainerLastNameUsesNameFields() {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername("john.doe");
        workload.setTrainerFirstName("John");
        workload.setTrainerLastName("Doe");
        workload.setTrainerStatus(true);
        workload.setYears(new ArrayList<>());
        trainerWorkloadRepository.save(workload);

        assertThat(trainerWorkloadRepository.findByTrainerFirstNameAndTrainerLastName("John", "Doe"))
                .hasSize(1)
                .first()
                .extracting(TrainerWorkload::getTrainerUsername)
                .isEqualTo("john.doe");

        assertThat(trainerWorkloadRepository.findByTrainerFirstNameAndTrainerLastName("Jane", "Doe"))
                .isEmpty();
    }

    @Test
    void trainingSummaryDurationIsNumberAndTrainerStatusIsBoolean() {
        TrainerMonthSummary monthSummary = new TrainerMonthSummary();
        monthSummary.setMonth(6);
        monthSummary.setTrainingSummaryDuration(90);

        TrainerYearSummary yearSummary = new TrainerYearSummary();
        yearSummary.setYear(2024);
        yearSummary.setMonths(new ArrayList<>());
        yearSummary.getMonths().add(monthSummary);

        TrainerWorkload workload = new TrainerWorkload();
        workload.setTrainerUsername("type.check");
        workload.setTrainerFirstName("Type");
        workload.setTrainerLastName("Check");
        workload.setTrainerStatus(Boolean.TRUE);
        workload.setYears(new ArrayList<>());
        workload.getYears().add(yearSummary);

        TrainerWorkload saved = trainerWorkloadRepository.save(workload);

        assertThat(saved.getTrainerStatus()).isInstanceOf(Boolean.class).isTrue();
        assertThat(saved.getYears().get(0).getMonths().get(0).getTrainingSummaryDuration())
                .isInstanceOf(Integer.class)
                .isEqualTo(90);
    }
}
