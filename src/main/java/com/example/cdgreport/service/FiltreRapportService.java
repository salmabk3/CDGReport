package com.example.cdgreport.service;

import com.example.cdgreport.entity.FiltreRapport;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.FiltreRapportRepository;
import com.example.cdgreport.repository.RapportRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class FiltreRapportService {

    private static final Set<String> TYPES_AUTORISES =
            Set.of(
                    "TEXTE",
                    "NOMBRE",
                    "DATE",
                    "LISTE",
                    "BOOLEEN"
            );

    private final FiltreRapportRepository filtreRapportRepository;
    private final RapportRepository rapportRepository;

    public FiltreRapportService(
            FiltreRapportRepository filtreRapportRepository,
            RapportRepository rapportRepository
    ) {
        this.filtreRapportRepository =
                filtreRapportRepository;

        this.rapportRepository =
                rapportRepository;
    }

    /**
     * Retourne uniquement les filtres actifs
     * d'un rapport.
     *
     * Cette méthode sera utilisée côté employé
     * pour construire le formulaire de filtres.
     */
    @Transactional(readOnly = true)
    public List<FiltreRapport> trouverFiltresActifs(
            Long idRapport
    ) {

        verifierIdRapport(idRapport);

        return filtreRapportRepository
                .findByRapportIdRapportAndActifTrueOrderByOrdreAffichageAsc(
                        idRapport
                );
    }

    /**
     * Retourne tous les filtres d'un rapport,
     * qu'ils soient actifs ou non.
     *
     * Cette méthode sera utilisée côté DSI.
     */
    @Transactional(readOnly = true)
    public List<FiltreRapport> trouverTousLesFiltres(
            Long idRapport
    ) {

        verifierIdRapport(idRapport);

        return filtreRapportRepository
                .findByRapportIdRapportOrderByOrdreAffichageAsc(
                        idRapport
                );
    }

    /**
     * Retourne un filtre grâce à son identifiant.
     */
    @Transactional(readOnly = true)
    public FiltreRapport trouverParId(
            Long idFiltre
    ) {

        if (idFiltre == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du filtre est obligatoire."
            );
        }

        return filtreRapportRepository
                .findById(idFiltre)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Filtre introuvable."
                        )
                );
    }

    /**
     * Ajoute un filtre à un rapport.
     */
    @Transactional
    public FiltreRapport ajouterFiltre(
            Long idRapport,
            String nomParametre,
            String libelleFiltre,
            String typeFiltre,
            boolean obligatoire,
            Integer ordreAffichage,
            String valeurParDefaut,
            String valeursPossibles
    ) {

        Rapport rapport =
                trouverRapport(idRapport);

        String nomParametreNettoye =
                nettoyerNomParametre(
                        nomParametre
                );

        String libelleNettoye =
                nettoyerLibelle(
                        libelleFiltre
                );

        String typeNettoye =
                nettoyerType(
                        typeFiltre
                );

        verifierOrdreAffichage(
                ordreAffichage
        );

        verifierConfigurationListe(
                typeNettoye,
                valeursPossibles
        );

        boolean existeDeja =
                filtreRapportRepository
                        .existsByRapportIdRapportAndNomParametreIgnoreCase(
                                idRapport,
                                nomParametreNettoye
                        );

        if (existeDeja) {
            throw new IllegalArgumentException(
                    "Un filtre utilisant ce nom de paramètre existe déjà."
            );
        }

        FiltreRapport filtre =
                new FiltreRapport();

        filtre.setRapport(
                rapport
        );

        filtre.setNomParametre(
                nomParametreNettoye
        );

        filtre.setLibelleFiltre(
                libelleNettoye
        );

        filtre.setTypeFiltre(
                typeNettoye
        );

        filtre.setObligatoire(
                obligatoire
        );

        filtre.setOrdreAffichage(
                ordreAffichage
        );

        filtre.setValeurParDefaut(
                nettoyerValeurFacultative(
                        valeurParDefaut
                )
        );

        filtre.setValeursPossibles(
                nettoyerValeurFacultative(
                        valeursPossibles
                )
        );

        filtre.setActif(
                true
        );

        return filtreRapportRepository.save(
                filtre
        );
    }

    /**
     * Modifie un filtre existant.
     */
    @Transactional
    public FiltreRapport modifierFiltre(
            Long idFiltre,
            String nomParametre,
            String libelleFiltre,
            String typeFiltre,
            boolean obligatoire,
            Integer ordreAffichage,
            String valeurParDefaut,
            String valeursPossibles
    ) {

        FiltreRapport filtre =
                trouverParId(idFiltre);

        String nomParametreNettoye =
                nettoyerNomParametre(
                        nomParametre
                );

        String libelleNettoye =
                nettoyerLibelle(
                        libelleFiltre
                );

        String typeNettoye =
                nettoyerType(
                        typeFiltre
                );

        verifierOrdreAffichage(
                ordreAffichage
        );

        verifierConfigurationListe(
                typeNettoye,
                valeursPossibles
        );

        Long idRapport =
                filtre.getRapport()
                        .getIdRapport();

        filtreRapportRepository
                .findByRapportIdRapportAndNomParametreIgnoreCase(
                        idRapport,
                        nomParametreNettoye
                )
                .filter(filtreExistant ->
                        !filtreExistant
                                .getIdFiltre()
                                .equals(idFiltre)
                )
                .ifPresent(filtreExistant -> {
                    throw new IllegalArgumentException(
                            "Un autre filtre utilise déjà ce nom de paramètre."
                    );
                });

        filtre.setNomParametre(
                nomParametreNettoye
        );

        filtre.setLibelleFiltre(
                libelleNettoye
        );

        filtre.setTypeFiltre(
                typeNettoye
        );

        filtre.setObligatoire(
                obligatoire
        );

        filtre.setOrdreAffichage(
                ordreAffichage
        );

        filtre.setValeurParDefaut(
                nettoyerValeurFacultative(
                        valeurParDefaut
                )
        );

        filtre.setValeursPossibles(
                nettoyerValeurFacultative(
                        valeursPossibles
                )
        );

        return filtreRapportRepository.save(
                filtre
        );
    }

    /**
     * Désactive un filtre sans le supprimer.
     */
    @Transactional
    public void desactiverFiltre(
            Long idFiltre
    ) {

        FiltreRapport filtre =
                trouverParId(idFiltre);

        filtre.setActif(
                false
        );

        filtreRapportRepository.save(
                filtre
        );
    }

    /**
     * Réactive un filtre précédemment désactivé.
     */
    @Transactional
    public void reactiverFiltre(
            Long idFiltre
    ) {

        FiltreRapport filtre =
                trouverParId(idFiltre);

        filtre.setActif(
                true
        );

        filtreRapportRepository.save(
                filtre
        );
    }

    /**
     * Supprime définitivement un filtre.
     */
    @Transactional
    public void supprimerFiltre(
            Long idFiltre
    ) {

        FiltreRapport filtre =
                trouverParId(idFiltre);

        filtreRapportRepository.delete(
                filtre
        );
    }

    /**
     * Retourne le nombre de filtres actifs
     * associés à un rapport.
     */
    @Transactional(readOnly = true)
    public long compterFiltresActifs(
            Long idRapport
    ) {

        verifierIdRapport(idRapport);

        return filtreRapportRepository
                .countByRapportIdRapportAndActifTrue(
                        idRapport
                );
    }

    /**
     * Recherche le rapport concerné.
     */
    private Rapport trouverRapport(
            Long idRapport
    ) {

        verifierIdRapport(
                idRapport
        );

        return rapportRepository
                .findById(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rapport introuvable."
                        )
                );
    }

    /**
     * Vérifie l'identifiant du rapport.
     */
    private void verifierIdRapport(
            Long idRapport
    ) {

        if (idRapport == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du rapport est obligatoire."
            );
        }
    }

    /**
     * Vérifie et nettoie le nom technique
     * du paramètre.
     */
    private String nettoyerNomParametre(
            String nomParametre
    ) {

        if (
                nomParametre == null
                        || nomParametre.isBlank()
        ) {
            throw new IllegalArgumentException(
                    "Le nom du paramètre est obligatoire."
            );
        }

        String valeur =
                nomParametre.trim();

        if (
                !valeur.matches(
                        "[a-zA-Z][a-zA-Z0-9_]*"
                )
        ) {
            throw new IllegalArgumentException(
                    "Le nom du paramètre doit commencer par une lettre "
                            + "et contenir uniquement des lettres, "
                            + "des chiffres ou le caractère underscore."
            );
        }

        if (valeur.length() > 100) {
            throw new IllegalArgumentException(
                    "Le nom du paramètre ne doit pas dépasser 100 caractères."
            );
        }

        return valeur;
    }

    /**
     * Vérifie le libellé affiché
     * à l'utilisateur.
     */
    private String nettoyerLibelle(
            String libelleFiltre
    ) {

        if (
                libelleFiltre == null
                        || libelleFiltre.isBlank()
        ) {
            throw new IllegalArgumentException(
                    "Le libellé du filtre est obligatoire."
            );
        }

        String valeur =
                libelleFiltre.trim();

        if (valeur.length() > 150) {
            throw new IllegalArgumentException(
                    "Le libellé du filtre ne doit pas dépasser 150 caractères."
            );
        }

        return valeur;
    }

    /**
     * Vérifie le type du filtre.
     */
    private String nettoyerType(
            String typeFiltre
    ) {

        if (
                typeFiltre == null
                        || typeFiltre.isBlank()
        ) {
            throw new IllegalArgumentException(
                    "Le type du filtre est obligatoire."
            );
        }

        String valeur =
                typeFiltre
                        .trim()
                        .toUpperCase();

        if (!TYPES_AUTORISES.contains(valeur)) {
            throw new IllegalArgumentException(
                    "Type de filtre invalide."
            );
        }

        return valeur;
    }

    /**
     * Vérifie l'ordre d'affichage.
     */
    private void verifierOrdreAffichage(
            Integer ordreAffichage
    ) {

        if (
                ordreAffichage == null
                        || ordreAffichage <= 0
        ) {
            throw new IllegalArgumentException(
                    "L'ordre d'affichage doit être supérieur à zéro."
            );
        }
    }

    /**
     * Vérifie que les filtres de type LISTE
     * possèdent des valeurs possibles.
     */
    private void verifierConfigurationListe(
            String typeFiltre,
            String valeursPossibles
    ) {

        if (
                "LISTE".equals(typeFiltre)
                        && (
                        valeursPossibles == null
                                || valeursPossibles.isBlank()
                )
        ) {
            throw new IllegalArgumentException(
                    "Les valeurs possibles sont obligatoires "
                            + "pour un filtre de type LISTE."
            );
        }
    }

    /**
     * Nettoie les champs facultatifs.
     */
    private String nettoyerValeurFacultative(
            String valeur
    ) {

        if (
                valeur == null
                        || valeur.isBlank()
        ) {
            return null;
        }

        return valeur.trim();
    }
}