package com.pethealthtracker.controller;

import com.pethealthtracker.dto.PetRequestDTO;
import com.pethealthtracker.dto.PetResponseDTO;
import com.pethealthtracker.service.PetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    // ── GET /pets ──────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<PetResponseDTO>> getAllPets() {
        List<PetResponseDTO> pets = petService.getAllPets();
        return ResponseEntity.ok(pets);
    }

    // ── POST /pets ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<PetResponseDTO> createPet(
            @Valid @RequestBody PetRequestDTO requestDTO) {

        PetResponseDTO created = petService.createPet(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── GET /pets/{id} ─────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<PetResponseDTO> getPetById(
            @PathVariable Long id) {

        PetResponseDTO pet = petService.getPetById(id);
        return ResponseEntity.ok(pet);
    }

    // ── PUT /pets/{id} ─────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<PetResponseDTO> updatePet(
            @PathVariable Long id,
            @Valid @RequestBody PetRequestDTO requestDTO) {

        PetResponseDTO updated = petService.updatePet(id, requestDTO);
        return ResponseEntity.ok(updated);
    }

    // ── DELETE /pets/{id} ──────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(
            @PathVariable Long id) {

        petService.deletePet(id);
        return ResponseEntity.noContent().build();
    }
}
