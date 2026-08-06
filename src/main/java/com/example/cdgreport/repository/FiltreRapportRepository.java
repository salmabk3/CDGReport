package com.example.cdgreport.repository;

import com.example.cdgreport.entity.FiltreRapport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FiltreRapportRepository
        extends JpaRepository<FiltreRapport, Long> {

    /**
     * Retourne tous les filtres actifs
     * d'un rapport dans leur ordre d'affichage.
     */
    List<FiltreRapport>
    findByRapportIdRapportAndActifTrueOrderByOrdreAffichageAsc(
            Long idRapport
    );

    /**
     * Retourne tous les filtres d'un rapport,
     * actifs ou non.
     */
    List<FiltreRapport>
    findByRapportIdRapportOrderByOrdreAffichageAsc(
            Long idRapport
    );

    /**
     * Recherche un filtre précis grâce
     * au rapport et au nom du paramètre.
     */
    Optional<FiltreRapport>
    findByRapportIdRapportAndNomParametreIgnoreCase(
            Long idRapport,
            String nomParametre
    );

    /**
     * Vérifie si un paramètre existe déjà
     * pour ce rapport.
     */
    boolean
    existsByRapportIdRapportAndNomParametreIgnoreCase(
            Long idRapport,
            String nomParametre
    );

    /**
     * Compte les filtres actifs d'un rapport.
     */
    long countByRapportIdRapportAndActifTrue(
            Long idRapport
    );
}