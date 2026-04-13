package com.pethealthtracker.service.impl;

import com.pethealthtracker.dto.VetRequestDTO;
import com.pethealthtracker.dto.VetResponseDTO;
import com.pethealthtracker.exception.DuplicateResourceException;
import com.pethealthtracker.exception.ResourceNotFoundException;
import com.pethealthtracker.model.Pet;
import com.pethealthtracker.model.Vet;
import com.pethealthtracker.repository.PetRepository;
import com.pethealthtracker.repository.VetRepository;
import com.pethealthtracker.service.VetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VetServiceImpl implements VetService {

    private final VetRepository vetRepository;
    private final PetRepository petRepository;

    // ── Assign Vet to Pet ──────────────────────────────────────

    @Override
    @Transactional
    public VetResponseDTO assignVet(Long petId, VetRequestDTO dto) {
        log.info("Assigning vet to petId={}", petId);

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + petId));

        if (vetRepository.existsByPet_Id(petId)) {
            throw new DuplicateResourceException(
                "Pet with id " + petId + " already has a vet assigned. " +
                "Remove existing vet before assigning a new one."
            );
        }

        Vet vet = Vet.builder()
                .name(dto.getName())
                .contact(dto.getContact())
                .clinicName(dto.getClinicName())
                .pet(pet)
                .build();

        Vet saved = vetRepository.save(vet);
        log.info("Vet assigned with id={} to petId={}", saved.getId(), petId);
        return mapToResponseDTO(saved);
    }

    // ── Get Vet for Pet ────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public VetResponseDTO getVetByPetId(Long petId) {
        log.info("Fetching vet for petId={}", petId);

        // Confirm pet exists first
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet not found with id: " + petId);
        }

        Vet vet = vetRepository.findByPet_Id(petId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "No vet assigned to pet with id: " + petId
                ));

        return mapToResponseDTO(vet);
    }

    // ── Helpers ────────────────────────────────────────────────

    private VetResponseDTO mapToResponseDTO(Vet vet) {
        return VetResponseDTO.builder()
                .id(vet.getId())
                .name(vet.getName())
                .contact(vet.getContact())
                .clinicName(vet.getClinicName())
                .petId(vet.getPet().getId())
                .build();
    }
}
