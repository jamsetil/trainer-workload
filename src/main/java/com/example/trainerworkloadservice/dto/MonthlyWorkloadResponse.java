package com.example.trainerworkloadservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MonthlyWorkloadResponse {

    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private Boolean trainerStatus;
    private Integer year;
    private Integer month;
    private Integer trainingSummaryDuration;
}
