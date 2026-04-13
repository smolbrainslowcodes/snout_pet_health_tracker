package com.pethealthtracker.controller;

import com.pethealthtracker.dto.VetRequestDTO;
import com.pethealthtracker.dto.VetResponseDTO;
import com.pethealthtracker.service.VetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class VetController {

    private final VetService vetService;

    @PostMapping("/pets/{petId}/vet")
    public ResponseEntity<VetResponseDTO> assignVet(
            @PathVariable Long petId,
            @Valid @RequestBody VetRequestDTO requestDTO) {

        VetResponseDTO created = vetService.assignVet(petId, requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/pets/{petId}/vet")
    public ResponseEntity<VetResponseDTO> getVetByPetId(@PathVariable Long petId) {
        VetResponseDTO vet = vetService.getVetByPetId(petId);
        return ResponseEntity.ok(vet);
    }
}
