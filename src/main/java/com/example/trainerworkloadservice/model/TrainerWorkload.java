package com.example.trainerworkloadservice.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TrainerWorkload {
    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private Boolean trainerStatus;
    private List<TrainerYearSummary> years = new ArrayList<>();
}
