package com.example.trainerworkloadservice.model;

import lombok.Data;

/**
 * Note 3: trainingSummaryDuration is a number type (Integer).
 * Validation belongs on request DTOs / service logic — not on this internal Mongo model.
 */
@Data
public class TrainerMonthSummary {

    private Integer month;

    private Integer trainingSummaryDuration;
}
