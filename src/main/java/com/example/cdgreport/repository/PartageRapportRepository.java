package com.example.cdgreport.repository;

import com.example.cdgreport.entity.PartageRapport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PartageRapportRepository
        extends JpaRepository<PartageRapport, Long> {

    /**
     * Recherche un partage existant pour
     * un rapport et un destinataire.
     */
    Optional<PartageRapport>
    findByRapportIdRapportAndDestinataireIdUtilisateur(
            Long idRapport,
            Long idDestinataire
    );

    /**
     * Retourne les rapports actifs,
     * consultables et non expirés reçus
     * par un utilisateur.
     */
    @Query("""
        SELECT DISTINCT partage
        FROM PartageRapport partage
        JOIN FETCH partage.rapport rapport
        JOIN FETCH partage.partageur partageur
        WHERE LOWER(partage.destinataire.usernameAd)
              = LOWER(:usernameAd)
          AND partage.actif = true
          AND partage.autorisationConsultation = true
          AND (
              partage.dateExpiration IS NULL
              OR partage.dateExpiration > :maintenant
          )
        ORDER BY partage.datePartage DESC
    """)
    List<PartageRapport>
    trouverRapportsPartagesAvecUtilisateur(
            @Param("usernameAd")
            String usernameAd,

            @Param("maintenant")
            LocalDateTime maintenant
    );

    /**
     * Retourne tous les partages créés
     * par un utilisateur, y compris
     * les partages retirés.
     */
    @Query("""
        SELECT DISTINCT partage
        FROM PartageRapport partage
        JOIN FETCH partage.rapport rapport
        JOIN FETCH partage.destinataire destinataire
        WHERE LOWER(partage.partageur.usernameAd)
              = LOWER(:usernameAd)
        ORDER BY partage.datePartage DESC
    """)
    List<PartageRapport>
    trouverPartagesEffectuesParUtilisateur(
            @Param("usernameAd")
            String usernameAd
    );

    /**
     * Recherche un partage valide pour permettre
     * à un destinataire de consulter un rapport.
     */
    @Query("""
        SELECT DISTINCT partage
        FROM PartageRapport partage
        JOIN FETCH partage.rapport rapport
        JOIN FETCH partage.partageur partageur
        WHERE rapport.idRapport = :idRapport
          AND LOWER(partage.destinataire.usernameAd)
              = LOWER(:usernameAd)
          AND partage.actif = true
          AND partage.autorisationConsultation = true
          AND (
              partage.dateExpiration IS NULL
              OR partage.dateExpiration > :maintenant
          )
    """)
    Optional<PartageRapport>
    trouverPartageActifAutorise(
            @Param("idRapport")
            Long idRapport,

            @Param("usernameAd")
            String usernameAd,

            @Param("maintenant")
            LocalDateTime maintenant
    );
}