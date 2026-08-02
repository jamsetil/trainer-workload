package com.example.trainerworkloadservice.dto;

import com.example.trainerworkloadservice.enums.ActionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

/**
 * Note 2: required validations for incoming workload events/requests.
 * Note 4: isActive maps to Boolean trainer status.
 */
@Data
public class TrainerWorkloadRequest {

    @NotBlank(message = "trainerUsername is required")
    private String trainerUsername;

    @NotBlank(message = "trainerFirstName is required")
    private String trainerFirstName;

    @NotBlank(message = "trainerLastName is required")
    private String trainerLastName;

    @NotNull(message = "isActive is required")
    private Boolean isActive;

    @NotNull(message = "trainingDate is required")
    private LocalDate trainingDate;

    @NotNull(message = "trainingDuration is required")
    @Positive(message = "trainingDuration must be a positive number")
    private Integer trainingDuration;

    private ActionType actionType;
}
