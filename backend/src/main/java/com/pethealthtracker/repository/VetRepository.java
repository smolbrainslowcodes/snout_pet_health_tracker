package com.pethealthtracker.repository;

import com.pethealthtracker.model.Vet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VetRepository extends JpaRepository<Vet, Long> {

    boolean existsByPet_Id(Long petId);

    Optional<Vet> findByPet_Id(Long petId);
}
