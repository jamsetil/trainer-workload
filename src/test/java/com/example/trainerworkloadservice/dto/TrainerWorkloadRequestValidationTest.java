package com.example.trainerworkloadservice.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TrainerWorkloadRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void validRequestPassesValidation() {
        assertThat(validator.validate(validRequest())).isEmpty();
    }

    @Test
    void blankUsernameFailsValidation() {
        TrainerWorkloadRequest request = validRequest();
        request.setTrainerUsername(" ");

        Set<ConstraintViolation<TrainerWorkloadRequest>> violations = validator.validate(request);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("trainerUsername"));
    }

    @Test
    void nullIsActiveFailsValidation() {
        TrainerWorkloadRequest request = validRequest();
        request.setIsActive(null);

        Set<ConstraintViolation<TrainerWorkloadRequest>> violations = validator.validate(request);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("isActive"));
    }

    @Test
    void nonPositiveDurationFailsValidation() {
        TrainerWorkloadRequest request = validRequest();
        request.setTrainingDuration(0);

        Set<ConstraintViolation<TrainerWorkloadRequest>> violations = validator.validate(request);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("trainingDuration"));
    }

    private TrainerWorkloadRequest validRequest() {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("john.doe");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setIsActive(true);
        request.setTrainingDate(LocalDate.of(2024, 6, 15));
        request.setTrainingDuration(120);
        return request;
    }
}
