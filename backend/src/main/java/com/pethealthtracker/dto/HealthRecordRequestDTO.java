package com.pethealthtracker.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealthRecordRequestDTO {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Weight is required")
    private Double weight;

    @NotNull(message = "Temperature is required")
    private Double temperature;

    private String vaccination;
    private String notes;
}
