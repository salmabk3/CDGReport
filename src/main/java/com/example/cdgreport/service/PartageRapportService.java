package com.example.cdgreport.service;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.PartageRapport;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.PartageRapportRepository;
import com.example.cdgreport.repository.RapportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PartageRapportService {

    private static final int TAILLE_MAX_MESSAGE_PARTAGE = 500;

    private final PartageRapportRepository partageRapportRepository;
    private final RapportRepository rapportRepository;
    private final AppUserRepository appUserRepository;

    public PartageRapportService(
            PartageRapportRepository partageRapportRepository,
            RapportRepository rapportRepository,
            AppUserRepository appUserRepository
    ) {
        this.partageRapportRepository =
                partageRapportRepository;

        this.rapportRepository =
                rapportRepository;

        this.appUserRepository =
                appUserRepository;
    }

    /**
     * Accorde à un utilisateur l'accès
     * à un rapport disponible.
     *
     * Si un partage existe déjà pour le même rapport
     * et le même destinataire, il est réactivé
     * et ses autorisations sont mises à jour.
     */
    @Transactional
    public PartageRapport partagerRapport(
            Long idRapport,
            Long idDestinataire,
            String usernamePartageur,
            boolean autorisationExport,
            LocalDateTime dateExpiration,
            String messagePartage
    ) {

        verifierParametresPartage(
                idRapport,
                idDestinataire,
                usernamePartageur
        );

        AppUser partageur =
                trouverUtilisateur(
                        usernamePartageur
                );

        AppUser destinataire =
                appUserRepository
                        .findById(
                                idDestinataire
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Utilisateur destinataire introuvable."
                                )
                        );

        Rapport rapport =
                trouverRapport(
                        idRapport
                );

        /*
         * Seul le propriétaire logique du rapport
         * peut accorder un accès.
         */
        verifierAutorisationPartage(
                rapport,
                partageur
        );

        /*
         * Seuls les rapports disponibles
         * peuvent être partagés.
         */
        verifierRapportDisponible(
                rapport
        );

        /*
         * Un utilisateur ne peut pas partager
         * un rapport avec lui-même.
         */
        if (
                partageur.getIdUtilisateur()
                        .equals(
                                destinataire.getIdUtilisateur()
                        )
        ) {
            throw new IllegalArgumentException(
                    "Vous possédez déjà l'accès à ce rapport."
            );
        }

        verifierDateExpiration(
                dateExpiration
        );

        String messageNettoye =
                nettoyerMessagePartage(
                        messagePartage
                );

        /*
         * Recherche un éventuel ancien partage.
         *
         * Grâce à cela, on évite une erreur liée
         * à la contrainte UNIQUE
         * (id_rapport, id_destinataire).
         */
        PartageRapport partage =
                partageRapportRepository
                        .findByRapportIdRapportAndDestinataireIdUtilisateur(
                                idRapport,
                                idDestinataire
                        )
                        .orElseGet(
                                PartageRapport::new
                        );

        partage.setRapport(
                rapport
        );

        partage.setPartageur(
                partageur
        );

        partage.setDestinataire(
                destinataire
        );

        partage.setAutorisationConsultation(
                true
        );

        partage.setAutorisationExport(
                autorisationExport
        );

        partage.setActif(
                true
        );

        partage.setDatePartage(
                LocalDateTime.now()
        );

        partage.setDateExpiration(
                dateExpiration
        );

        partage.setMessagePartage(
                messageNettoye
        );

        return partageRapportRepository
                .save(
                        partage
                );
    }

    /**
     * Retourne tous les rapports actifs
     * partagés avec l'utilisateur connecté.
     */
    @Transactional(readOnly = true)
    public List<PartageRapport>
    trouverRapportsPartagesAvecMoi(
            String usernameAd
    ) {

        verifierUsername(
                usernameAd
        );

        return partageRapportRepository
                .trouverRapportsPartagesAvecUtilisateur(
                        usernameAd,
                        LocalDateTime.now()
                );
    }

    /**
     * Retourne tous les partages effectués
     * par l'utilisateur connecté.
     *
     * Les partages retirés restent visibles
     * afin de conserver l'historique.
     */
    @Transactional(readOnly = true)
    public List<PartageRapport>
    trouverMesPartages(
            String usernameAd
    ) {

        verifierUsername(
                usernameAd
        );

        return partageRapportRepository
                .trouverPartagesEffectuesParUtilisateur(
                        usernameAd
                );
    }

    /**
     * Retourne un partage uniquement
     * si l'utilisateur connecté est bien
     * le destinataire autorisé.
     */
    @Transactional(readOnly = true)
    public PartageRapport trouverPartageAutorise(
            Long idRapport,
            String usernameAd
    ) {

        if (idRapport == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du rapport est obligatoire."
            );
        }

        verifierUsername(
                usernameAd
        );

        return partageRapportRepository
                .trouverPartageActifAutorise(
                        idRapport,
                        usernameAd,
                        LocalDateTime.now()
                )
                .orElseThrow(() ->
                        new SecurityException(
                                "Vous n'êtes pas autorisé à consulter ce rapport."
                        )
                );
    }

    /**
     * Retourne le rapport partagé autorisé
     * à l'utilisateur connecté.
     */
    @Transactional(readOnly = true)
    public Rapport trouverRapportPartageAutorise(
            Long idRapport,
            String usernameAd
    ) {

        PartageRapport partage =
                trouverPartageAutorise(
                        idRapport,
                        usernameAd
                );

        return partage.getRapport();
    }

    /**
     * Vérifie que l'utilisateur peut exporter
     * un rapport qui lui a été partagé.
     */
    @Transactional(readOnly = true)
    public void verifierAutorisationExport(
            Long idRapport,
            String usernameAd
    ) {

        PartageRapport partage =
                trouverPartageAutorise(
                        idRapport,
                        usernameAd
                );

        if (!partage.isAutorisationExport()) {
            throw new SecurityException(
                    "L'export de ce rapport ne vous a pas été autorisé."
            );
        }
    }

    /**
     * Retire l'accès précédemment accordé.
     *
     * Le partage n'est pas supprimé afin
     * de conserver son historique.
     */
    @Transactional
    public void retirerPartage(
            Long idPartage,
            String usernamePartageur
    ) {

        if (idPartage == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du partage est obligatoire."
            );
        }

        verifierUsername(
                usernamePartageur
        );

        PartageRapport partage =
                partageRapportRepository
                        .findById(
                                idPartage
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Partage introuvable."
                                )
                        );

        verifierProprietairePartage(
                partage,
                usernamePartageur
        );

        if (!partage.isActif()) {
            throw new IllegalArgumentException(
                    "L'accès à ce rapport a déjà été retiré."
            );
        }

        partage.setActif(
                false
        );

        partageRapportRepository.save(
                partage
        );
    }

    /**
     * Réactive un partage qui avait été retiré.
     */
    @Transactional
    public void reactiverPartage(
            Long idPartage,
            String usernamePartageur
    ) {

        if (idPartage == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du partage est obligatoire."
            );
        }

        verifierUsername(
                usernamePartageur
        );

        PartageRapport partage =
                partageRapportRepository
                        .findById(
                                idPartage
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Partage introuvable."
                                )
                        );

        verifierProprietairePartage(
                partage,
                usernamePartageur
        );

        verifierRapportDisponible(
                partage.getRapport()
        );

        partage.setActif(
                true
        );

        partage.setDatePartage(
                LocalDateTime.now()
        );

        partageRapportRepository.save(
                partage
        );
    }

    /**
     * Modifie l'autorisation d'export
     * d'un partage existant.
     */
    @Transactional
    public void modifierAutorisationExport(
            Long idPartage,
            String usernamePartageur,
            boolean autorisationExport
    ) {

        if (idPartage == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du partage est obligatoire."
            );
        }

        verifierUsername(
                usernamePartageur
        );

        PartageRapport partage =
                partageRapportRepository
                        .findById(
                                idPartage
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Partage introuvable."
                                )
                        );

        verifierProprietairePartage(
                partage,
                usernamePartageur
        );

        partage.setAutorisationExport(
                autorisationExport
        );

        partageRapportRepository.save(
                partage
        );
    }

    /**
     * Vérifie les paramètres obligatoires
     * d'une opération de partage.
     */
    private void verifierParametresPartage(
            Long idRapport,
            Long idDestinataire,
            String usernamePartageur
    ) {

        if (idRapport == null) {
            throw new IllegalArgumentException(
                    "Vous devez sélectionner un rapport."
            );
        }

        if (idDestinataire == null) {
            throw new IllegalArgumentException(
                    "Vous devez sélectionner un destinataire."
            );
        }

        verifierUsername(
                usernamePartageur
        );
    }

    /**
     * Vérifie l'utilisateur connecté.
     */
    private void verifierUsername(
            String usernameAd
    ) {

        if (
                usernameAd == null
                        || usernameAd.isBlank()
        ) {
            throw new SecurityException(
                    "Utilisateur non authentifié."
            );
        }
    }

    /**
     * Recherche un utilisateur grâce
     * à son identifiant Active Directory.
     */
    private AppUser trouverUtilisateur(
            String usernameAd
    ) {

        return appUserRepository
                .findByUsernameAdIgnoreCase(
                        usernameAd
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Utilisateur introuvable."
                        )
                );
    }

    /**
     * Recherche un rapport par son identifiant.
     */
    private Rapport trouverRapport(
            Long idRapport
    ) {

        return rapportRepository
                .findById(
                        idRapport
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rapport introuvable."
                        )
                );
    }

    /**
     * Vérifie que le rapport est disponible.
     */
    private void verifierRapportDisponible(
            Rapport rapport
    ) {

        if (
                rapport == null
                        || rapport.getStatut() == null
                        || !"DISPONIBLE".equalsIgnoreCase(
                        rapport.getStatut()
                )
        ) {
            throw new IllegalArgumentException(
                    "Seuls les rapports disponibles peuvent être partagés."
            );
        }
    }

    /**
     * Vérifie que l'utilisateur connecté
     * possède le droit d'accorder l'accès.
     *
     * EMPLOYE :
     * doit être le demandeur du rapport.
     *
     * DSI :
     * doit être le traitant du rapport.
     */
    private void verifierAutorisationPartage(
            Rapport rapport,
            AppUser partageur
    ) {

        if (
                rapport == null
                        || partageur == null
                        || partageur.getUsernameAd() == null
        ) {
            throw new SecurityException(
                    "Partage du rapport non autorisé."
            );
        }

        String usernamePartageur =
                partageur.getUsernameAd();

        boolean estDsi =
                "DSI".equalsIgnoreCase(
                        partageur.getTypeUtilisateur()
                );

        if (estDsi) {

            boolean estTraitant =
                    rapport.getTraitant() != null
                            && rapport
                            .getTraitant()
                            .getUsernameAd() != null
                            && rapport
                            .getTraitant()
                            .getUsernameAd()
                            .equalsIgnoreCase(
                                    usernamePartageur
                            );

            if (!estTraitant) {
                throw new SecurityException(
                        "Vous ne pouvez partager que les rapports que vous avez traités."
                );
            }

        } else {

            boolean estDemandeur =
                    rapport.getDemandeur() != null
                            && rapport
                            .getDemandeur()
                            .getUsernameAd() != null
                            && rapport
                            .getDemandeur()
                            .getUsernameAd()
                            .equalsIgnoreCase(
                                    usernamePartageur
                            );

            if (!estDemandeur) {
                throw new SecurityException(
                        "Vous ne pouvez partager que vos propres rapports."
                );
            }
        }
    }

    /**
     * Vérifie que seul le créateur du partage
     * peut modifier ou retirer l'accès.
     */
    private void verifierProprietairePartage(
            PartageRapport partage,
            String usernamePartageur
    ) {

        if (
                partage == null
                        || partage.getPartageur() == null
                        || partage
                        .getPartageur()
                        .getUsernameAd() == null
                        || !partage
                        .getPartageur()
                        .getUsernameAd()
                        .equalsIgnoreCase(
                                usernamePartageur
                        )
        ) {
            throw new SecurityException(
                    "Vous n'êtes pas autorisé à modifier ce partage."
            );
        }
    }

    /**
     * Vérifie que la date d'expiration
     * se situe dans le futur.
     */
    private void verifierDateExpiration(
            LocalDateTime dateExpiration
    ) {

        if (
                dateExpiration != null
                        && !dateExpiration.isAfter(
                        LocalDateTime.now()
                )
        ) {
            throw new IllegalArgumentException(
                    "La date d'expiration doit être située dans le futur."
            );
        }
    }

    /**
     * Nettoie et valide le message
     * facultatif associé au partage.
     */
    private String nettoyerMessagePartage(
            String messagePartage
    ) {

        if (messagePartage == null) {
            return null;
        }

        String messageNettoye =
                messagePartage.trim();

        if (messageNettoye.isBlank()) {
            return null;
        }

        if (
                messageNettoye.length()
                        > TAILLE_MAX_MESSAGE_PARTAGE
        ) {
            throw new IllegalArgumentException(
                    "Le message de partage ne peut pas dépasser "
                            + TAILLE_MAX_MESSAGE_PARTAGE
                            + " caractères."
            );
        }

        return messageNettoye;
    }
}