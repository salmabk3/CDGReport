package com.example.cdgreport.repository;

import com.example.cdgreport.entity.SourceDonnees;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface SourceDonneesRepository
        extends JpaRepository<SourceDonnees, Long> {

    Optional<SourceDonnees> findByNomSourceIgnoreCase(String nomSource);
    List<SourceDonnees> findAllByOrderByNomSourceAsc();
}