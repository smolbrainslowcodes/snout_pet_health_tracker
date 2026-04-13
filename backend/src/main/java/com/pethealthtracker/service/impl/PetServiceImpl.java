package com.pethealthtracker.service.impl;

import com.pethealthtracker.dto.PetRequestDTO;
import com.pethealthtracker.dto.PetResponseDTO;
import com.pethealthtracker.exception.DuplicateResourceException;
import com.pethealthtracker.exception.ResourceNotFoundException;
import com.pethealthtracker.model.Pet;
import com.pethealthtracker.repository.PetRepository;
import com.pethealthtracker.service.PetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    private final PetRepository petRepository;

    // ── Create ─────────────────────────────────────────────────

    @Override
    @Transactional
    public PetResponseDTO createPet(PetRequestDTO dto) {
        log.info("Creating pet: name={}, owner={}", dto.getName(), dto.getOwnerName());

        if (petRepository.existsByNameAndOwnerNameIgnoreCase(dto.getName(), dto.getOwnerName())) {
            throw new DuplicateResourceException(
                "Pet named '" + dto.getName() + "' already exists for owner '" + dto.getOwnerName() + "'"
            );
        }

        Pet pet = Pet.builder()
                .name(dto.getName())
                .species(dto.getSpecies())
                .age(dto.getAge())
                .ownerName(dto.getOwnerName())
                .build();

        Pet saved = petRepository.save(pet);
        log.info("Pet created with id={}", saved.getId());
        return mapToResponseDTO(saved);
    }

    // ── Read ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PetResponseDTO getPetById(Long id) {
        log.info("Fetching pet with id={}", id);
        Pet pet = findPetOrThrow(id);
        return mapToResponseDTO(pet);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PetResponseDTO> getAllPets() {
        log.info("Fetching all pets");
        return petRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ── Update ─────────────────────────────────────────────────

    @Override
    @Transactional
    public PetResponseDTO updatePet(Long id, PetRequestDTO dto) {
        log.info("Updating pet with id={}", id);
        Pet pet = findPetOrThrow(id);

        pet.setName(dto.getName());
        pet.setSpecies(dto.getSpecies());
        pet.setAge(dto.getAge());
        pet.setOwnerName(dto.getOwnerName());

        Pet updated = petRepository.save(pet);
        log.info("Pet updated with id={}", updated.getId());
        return mapToResponseDTO(updated);
    }

    // ── Delete ─────────────────────────────────────────────────

    @Override
    @Transactional
    public void deletePet(Long id) {
        log.info("Deleting pet with id={}", id);
        Pet pet = findPetOrThrow(id);
        petRepository.delete(pet);
        log.info("Pet deleted with id={}", id);
    }

    // ── Helpers ────────────────────────────────────────────────

    private Pet findPetOrThrow(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + id));
    }

    private PetResponseDTO mapToResponseDTO(Pet pet) {
        return PetResponseDTO.builder()
                .id(pet.getId())
                .name(pet.getName())
                .species(pet.getSpecies())
                .age(pet.getAge())
                .ownerName(pet.getOwnerName())
                .build();
    }
}
