package com.example.trainerworkloadservice.repository;

import com.example.trainerworkloadservice.model.TrainerMonthSummary;
import com.example.trainerworkloadservice.model.TrainerWorkload;
import com.example.trainerworkloadservice.model.TrainerYearSummary;
import org.bson.BsonBoolean;
import org.bson.BsonDocument;
import org.bson.BsonInt32;
import org.bson.BsonValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
class TrainerWorkloadRepositoryTest {

    @Autowired
    private TrainerWorkloadRepository trainerWorkloadRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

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
    void persistedDocumentStoresBooleanStatusAndIntegerDurationAsBsonTypes() {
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

        BsonDocument document = mongoTemplate.getCollection("trainer_workloads")
                .find(new org.bson.Document("_id", new org.bson.types.ObjectId(saved.getId())))
                .first()
                .toBsonDocument();

        assertThat(document.get("trainerStatus")).isInstanceOf(BsonBoolean.class);
        assertThat(document.getBoolean("trainerStatus").getValue()).isTrue();

        BsonValue duration = document
                .getArray("years")
                .get(0)
                .asDocument()
                .getArray("months")
                .get(0)
                .asDocument()
                .get("trainingSummaryDuration");

        assertThat(duration).isInstanceOf(BsonInt32.class);
        assertThat(duration.asInt32().getValue()).isEqualTo(90);
    }
}
