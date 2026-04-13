package com.pethealthtracker.repository;

import com.pethealthtracker.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {

    // Find all pets by owner name (case-insensitive)
    List<Pet> findByOwnerNameIgnoreCase(String ownerName);

    // Find all pets of a specific species
    List<Pet> findBySpeciesIgnoreCase(String species);

    // Check if a pet with given name belongs to an owner
    boolean existsByNameAndOwnerNameIgnoreCase(String name, String ownerName);

    // Fetch pet together with its health records in one query (avoids N+1)
    @Query("SELECT p FROM Pet p LEFT JOIN FETCH p.healthRecords WHERE p.id = :id")
    Optional<Pet> findByIdWithHealthRecords(@Param("id") Long id);

    // Fetch pet together with its vet in one query
    @Query("SELECT p FROM Pet p LEFT JOIN FETCH p.vet WHERE p.id = :id")
    Optional<Pet> findByIdWithVet(@Param("id") Long id);
}
