package com.example.trainerworkloadservice.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TrainerYearSummary {

    private Integer year;
    private List<TrainerMonthSummary> months = new ArrayList<>();
}
