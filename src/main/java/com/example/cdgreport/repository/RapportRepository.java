package com.example.cdgreport.repository;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Rapport;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RapportRepository
        extends JpaRepository<Rapport, Long> {

    List<Rapport> findByDemandeurOrderByDateDemandeDesc(
            AppUser demandeur
    );

    List<Rapport> findAllByOrderByDateDemandeDesc();

    List<Rapport> findByStatutOrderByDateDemandeAsc(
            String statut
    );

    List<Rapport> findByStatutOrderByDateResultatDesc(
            String statut
    );

    /*
     * Rapports appartenant à l'employé connecté.
     */
    List<Rapport>
    findByStatutAndDemandeurUsernameAdOrderByDateResultatDesc(
            String statut,
            String usernameAd
    );

    /*
     * Rapports traités par la DSI connectée.
     */
    List<Rapport>
    findByStatutAndTraitantUsernameAdOrderByDateResultatDesc(
            String statut,
            String usernameAd
    );

    @EntityGraph(attributePaths = {
            "demandeur",
            "traitant",
            "sourceDonnees"
    })
    Optional<Rapport> findDetailByIdRapport(
            Long idRapport
    );
}