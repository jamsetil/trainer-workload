package com.example.trainerworkloadservice.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Note 3: trainingSummaryDuration is a number type (Integer).
 */
@Data
public class TrainerMonthSummary {

    @NotNull
    @Min(1)
    @Max(12)
    private Integer month;

    @NotNull
    @Min(0)
    private Integer trainingSummaryDuration;
}
