package com.example.trainerworkloadservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Trainer's training summary document.
 * Note 1: compound index on first name + last name for search.
 * Note 4: trainerStatus is Boolean.
 */
@Data
@Document(collection = "trainer_workloads")
@CompoundIndexes({
        @CompoundIndex(
                name = "trainer_name_idx",
                def = "{'trainerFirstName': 1, 'trainerLastName': 1}"
        )
})
public class TrainerWorkload {

    @Id
    private String id;

    @Indexed(unique = true)
    private String trainerUsername;

    private String trainerFirstName;
    private String trainerLastName;
    private Boolean trainerStatus;
    private List<TrainerYearSummary> years = new ArrayList<>();
}
