package com.pethealthtracker.service;

import com.pethealthtracker.dto.HealthRecordRequestDTO;
import com.pethealthtracker.dto.HealthRecordResponseDTO;

import java.util.List;

public interface HealthRecordService {
    HealthRecordResponseDTO createRecord(Long petId, HealthRecordRequestDTO requestDTO);
    List<HealthRecordResponseDTO> getRecordsByPetId(Long petId);
    HealthRecordResponseDTO updateRecord(Long recordId, HealthRecordRequestDTO requestDTO);
    void deleteRecord(Long recordId);
}
