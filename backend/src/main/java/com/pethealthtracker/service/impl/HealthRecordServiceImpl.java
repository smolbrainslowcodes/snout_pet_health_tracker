package com.pethealthtracker.service.impl;

import com.pethealthtracker.dto.HealthRecordRequestDTO;
import com.pethealthtracker.dto.HealthRecordResponseDTO;
import com.pethealthtracker.exception.ResourceNotFoundException;
import com.pethealthtracker.model.HealthRecord;
import com.pethealthtracker.model.Pet;
import com.pethealthtracker.repository.HealthRecordRepository;
import com.pethealthtracker.repository.PetRepository;
import com.pethealthtracker.service.HealthRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthRecordServiceImpl implements HealthRecordService {

    private final HealthRecordRepository healthRecordRepository;
    private final PetRepository petRepository;

    @Override
    @Transactional
    public HealthRecordResponseDTO createRecord(Long petId, HealthRecordRequestDTO dto) {
        log.info("Creating health record for petId={}", petId);
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + petId));

        HealthRecord record = HealthRecord.builder()
                .date(dto.getDate())
                .weight(dto.getWeight())
                .temperature(dto.getTemperature())
                .vaccination(dto.getVaccination())
                .notes(dto.getNotes())
                .pet(pet)
                .build();

        HealthRecord saved = healthRecordRepository.save(record);
        return mapToResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthRecordResponseDTO> getRecordsByPetId(Long petId) {
        log.info("Fetching health records for petId={}", petId);
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet not found with id: " + petId);
        }
        return healthRecordRepository.findByPet_IdOrderByDateDesc(petId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public HealthRecordResponseDTO updateRecord(Long recordId, HealthRecordRequestDTO dto) {
        log.info("Updating health record id={}", recordId);
        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Health record not found with id: " + recordId));

        record.setDate(dto.getDate());
        record.setWeight(dto.getWeight());
        record.setTemperature(dto.getTemperature());
        record.setVaccination(dto.getVaccination());
        record.setNotes(dto.getNotes());

        HealthRecord updated = healthRecordRepository.save(record);
        return mapToResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteRecord(Long recordId) {
        log.info("Deleting health record id={}", recordId);
        HealthRecord record = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Health record not found with id: " + recordId));
        healthRecordRepository.delete(record);
    }

    private HealthRecordResponseDTO mapToResponseDTO(HealthRecord record) {
        return HealthRecordResponseDTO.builder()
                .id(record.getId())
                .petId(record.getPet().getId())
                .date(record.getDate())
                .weight(record.getWeight())
                .temperature(record.getTemperature())
                .vaccination(record.getVaccination())
                .notes(record.getNotes())
                .build();
    }
}
