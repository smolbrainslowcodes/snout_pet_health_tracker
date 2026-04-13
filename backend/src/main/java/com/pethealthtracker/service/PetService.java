package com.pethealthtracker.service;

import com.pethealthtracker.dto.PetRequestDTO;
import com.pethealthtracker.dto.PetResponseDTO;

import java.util.List;

public interface PetService {
    PetResponseDTO createPet(PetRequestDTO requestDTO);
    PetResponseDTO getPetById(Long id);
    List<PetResponseDTO> getAllPets();
    PetResponseDTO updatePet(Long id, PetRequestDTO requestDTO);
    void deletePet(Long id);
}
