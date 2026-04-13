package com.pethealthtracker.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetResponseDTO {

    private Long id;
    private String name;
    private String species;
    private int age;
    private String ownerName;
}
