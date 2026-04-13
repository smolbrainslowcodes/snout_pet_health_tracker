package com.pethealthtracker.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VetResponseDTO {

    private Long id;
    private String name;
    private String contact;
    private String clinicName;
    private Long petId;
}
