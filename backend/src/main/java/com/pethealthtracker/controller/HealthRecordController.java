package com.pethealthtracker.controller;

import com.pethealthtracker.dto.HealthRecordRequestDTO;
import com.pethealthtracker.dto.HealthRecordResponseDTO;
import com.pethealthtracker.service.HealthRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    // ── GET /pets/{id}/records ─────────────────────────────────
    @GetMapping("/pets/{id}/records")
    public ResponseEntity<List<HealthRecordResponseDTO>> getRecordsByPetId(
            @PathVariable Long id) {

        List<HealthRecordResponseDTO> records =
                healthRecordService.getRecordsByPetId(id);
        return ResponseEntity.ok(records);
    }

    // ── POST /pets/{id}/records ────────────────────────────────
    @PostMapping("/pets/{id}/records")
    public ResponseEntity<HealthRecordResponseDTO> createRecord(
            @PathVariable Long id,
            @Valid @RequestBody HealthRecordRequestDTO requestDTO) {

        HealthRecordResponseDTO created =
                healthRecordService.createRecord(id, requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── PUT /records/{recordId} ────────────────────────────────
    @PutMapping("/records/{recordId}")
    public ResponseEntity<HealthRecordResponseDTO> updateRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody HealthRecordRequestDTO requestDTO) {

        HealthRecordResponseDTO updated =
                healthRecordService.updateRecord(recordId, requestDTO);
        return ResponseEntity.ok(updated);
    }

    // ── DELETE /records/{recordId} ─────────────────────────────
    @DeleteMapping("/records/{recordId}")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable Long recordId) {

        healthRecordService.deleteRecord(recordId);
        return ResponseEntity.noContent().build();
    }
}
