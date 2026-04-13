package com.pethealthtracker.service;

import com.pethealthtracker.dto.VetRequestDTO;
import com.pethealthtracker.dto.VetResponseDTO;

public interface VetService {
    VetResponseDTO assignVet(Long petId, VetRequestDTO requestDTO);
    VetResponseDTO getVetByPetId(Long petId);
}
