package com.pethealthtracker.repository;

import com.pethealthtracker.model.HealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {

    // All records for a specific pet (ordered newest first)
    List<HealthRecord> findByPet_IdOrderByDateDesc(Long petId);

    // Records for a pet within a date range
    List<HealthRecord> findByPet_IdAndDateBetweenOrderByDateDesc(
            Long petId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Latest record for a pet
    Optional<HealthRecord> findTopByPet_IdOrderByDateDesc(Long petId);

    // Check if a record belongs to a specific pet (for ownership validation)
    boolean existsByIdAndPet_Id(Long recordId, Long petId);

    // All records containing a specific vaccination
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.pet.id = :petId " +
           "AND LOWER(hr.vaccination) LIKE LOWER(CONCAT('%', :vaccination, '%'))")
    List<HealthRecord> findByPetIdAndVaccinationContaining(
            @Param("petId") Long petId,
            @Param("vaccination") String vaccination
    );

    // Count records per pet
    long countByPet_Id(Long petId);
}
