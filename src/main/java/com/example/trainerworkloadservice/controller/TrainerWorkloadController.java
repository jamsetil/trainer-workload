package com.example.trainerworkloadservice.controller;

import com.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.trainerworkloadservice.dto.TrainerWorkloadRequest;
import com.example.trainerworkloadservice.logging.TransactionLogger;
import com.example.trainerworkloadservice.service.TrainerWorkloadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/trainer-workloads")
@RequiredArgsConstructor
@Validated
@Tag(name = "Trainer Workloads", description = "Trainer monthly workload operations")
@SecurityRequirement(name = "bearer-jwt")
public class TrainerWorkloadController {

    private final TrainerWorkloadService trainerWorkloadService;

    @PostMapping
    @Operation(summary = "Add trainer workload", description = "Adds training duration when a session is planned")
    public ResponseEntity<Void> addTrainerWorkload(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody TrainerWorkloadRequest request
    ) {
        TransactionLogger.executeVoid(
                "POST /api/v1/trainer-workloads",
                request,
                () -> trainerWorkloadService.addTrainerWorkload(request)
        );
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    @Operation(summary = "Delete trainer workload", description = "Subtracts training duration when a session is cancelled")
    public ResponseEntity<Void> deleteTrainerWorkload(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody TrainerWorkloadRequest request
    ) {
        TransactionLogger.executeVoid(
                "DELETE /api/v1/trainer-workloads",
                request,
                () -> trainerWorkloadService.deleteTrainerWorkload(request)
        );
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{trainerUsername}")
    @Operation(summary = "Get monthly trainer workload", description = "Returns training summary duration for a trainer and month")
    public ResponseEntity<MonthlyWorkloadResponse> getMonthlyWorkload(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String trainerUsername,
            @RequestParam int year,
            @RequestParam @Min(1) @Max(12) int month
    ) {
        String endpoint = "GET /api/v1/trainer-workloads/" + trainerUsername + "?year=" + year + "&month=" + month;
        MonthlyWorkloadResponse response = TransactionLogger.execute(
                endpoint,
                Map.of("trainerUsername", trainerUsername, "year", year, "month", month),
                () -> trainerWorkloadService.getMonthlyWorkload(trainerUsername, year, month)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Search trainers by name", description = "Uses compound index on first name and last name")
    public ResponseEntity<?> findByTrainerName(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam @NotBlank String firstName,
            @RequestParam @NotBlank String lastName
    ) {
        return ResponseEntity.ok(
                TransactionLogger.execute(
                        "GET /api/v1/trainer-workloads?firstName=&lastName=",
                        Map.of("firstName", firstName, "lastName", lastName),
                        () -> trainerWorkloadService.findByTrainerName(firstName, lastName)
                )
        );
    }
}
