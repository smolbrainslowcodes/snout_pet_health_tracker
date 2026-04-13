package com.pethealthtracker.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealthRecordResponseDTO {

    private Long id;
    private Long petId;
    private LocalDate date;
    private double weight;
    private double temperature;
    private String vaccination;
    private String notes;
}
