package com.example.cdgreport.service;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.entity.SourceDonnees;
import com.example.cdgreport.repository.SourceDonneesRepository;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.RapportRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RapportService {

    private final RapportRepository rapportRepository;
    private final AppUserRepository appUserRepository;
    private final MenuService menuService;
    private final SourceDonneesRepository sourceDonneesRepository;

    public RapportService(
            RapportRepository rapportRepository,
            AppUserRepository appUserRepository,
            MenuService menuService,
            SourceDonneesRepository sourceDonneesRepository
    ) {
        this.rapportRepository = rapportRepository;
        this.appUserRepository = appUserRepository;
        this.menuService = menuService;
        this.sourceDonneesRepository= sourceDonneesRepository;
    }

    /**
     * Crée dans une seule transaction :
     * 1. le rapport ;
     * 2. le menu existant ou nouveau ;
     * 3. le sous-menu associé au rapport.
     */
    @Transactional
    public Rapport creerDemande(
            String usernameAd,
            String titre,
            String descriptionBesoin,
            String modeMenu,
            Long idMenu,
            String nouveauLibelleMenu,
            String libelleSousMenu
    ) {
        validerDemande(
                titre,
                descriptionBesoin,
                libelleSousMenu
        );

        AppUser demandeur =
                trouverUtilisateurParUsername(usernameAd);

        Rapport rapport = new Rapport();

        rapport.setTitre(titre.trim());
        rapport.setDescriptionBesoin(
                descriptionBesoin.trim()
        );

        /*
         * Valeur autorisée par la contrainte SQL :
         * SOUMIS, EN_COURS, DISPONIBLE ou REJETE.
         */
        rapport.setStatut("SOUMIS");
        rapport.setDemandeur(demandeur);

        Rapport rapportEnregistre =
                rapportRepository.save(rapport);

        Menu menu = menuService.trouverOuCreerMenu(
                usernameAd,
                modeMenu,
                idMenu,
                nouveauLibelleMenu
        );

        menuService.creerSousMenu(
                usernameAd,
                menu,
                libelleSousMenu,
                rapportEnregistre
        );

        return rapportEnregistre;
    }

    /**
     * Retourne toutes les demandes créées
     * par l'utilisateur connecté.
     */
    @Transactional(readOnly = true)
    public List<Rapport> trouverDemandesUtilisateur(
            String usernameAd
    ) {
        AppUser demandeur =
                trouverUtilisateurParUsername(usernameAd);

        return rapportRepository
                .findByDemandeurOrderByDateDemandeDesc(
                        demandeur
                );
    }

    /**
     * Retourne un rapport uniquement lorsqu'il appartient
     * à l'utilisateur connecté.
     */
    @Transactional(readOnly = true)
    public Rapport trouverDemandeUtilisateur(
            Long idRapport,
            String usernameAd
    ) {
        Rapport rapport = rapportRepository
                .findDetailByIdRapport(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Demande de rapport introuvable."
                        )
                );

        String usernameDemandeur =
                rapport.getDemandeur().getUsernameAd();

        String usernameNormalise =
                normaliserUsername(usernameAd);

        if (!usernameDemandeur.equalsIgnoreCase(
                usernameNormalise
        )) {
            throw new AccessDeniedException(
                    "Vous n'êtes pas autorisé à consulter cette demande."
            );
        }

        return rapport;
    }
    /**
     * Retourne toutes les demandes pour DSI.
     */
    @Transactional(readOnly = true)
    public List<Rapport> trouverToutesLesDemandes(){

        return rapportRepository.findAllByOrderByDateDemandeDesc();
    }
    /**
     * Retourne le détail d'une demande pour la DSI.
     */
    @Transactional(readOnly = true)
    public Rapport trouverRapportPourDsi(Long idRapport){

        return rapportRepository
                .findDetailByIdRapport(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Demande de rapport introuvable"
                        )
                );
    }

    /**
     * Permet au DSI connecté de prendre
     * une demande en charge.
     */
    @Transactional
    public Rapport prendreEnCharge(Long idRapport,String usernameDsi){

        Rapport rapport = rapportRepository
                .findDetailByIdRapport(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Demande de rapport introuvable"));

        if(!"SOUMIS".equalsIgnoreCase(rapport.getStatut())){
            throw new IllegalStateException("Cette demande ne peut plus etre prise en charge");
        }

        AppUser traitant=
                trouverUtilisateurParUsername(usernameDsi);
        if(!"DSI".equalsIgnoreCase(traitant.getTypeUtilisateur())){
            throw new AccessDeniedException("Seul un utilisateur DSI peut prendre une demande en charge");

        }
        rapport.setTraitant(traitant);
        rapport.setStatut("EN_COURS");

        return rapportRepository.save(rapport);
    }

    //enregistrer la config du DSI
    @Transactional
    public Rapport enregistrerConfiguration(
            Long idRapport,
            Long idSource,
            String requeteSql,
            String usernameDsi){

        Rapport rapport = rapportRepository
                .findDetailByIdRapport(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException("Demande de rapport introuvable"));

        if(!"EN_COURS".equalsIgnoreCase(rapport.getStatut())){
            throw new IllegalStateException("La demande doit etre en cours de traitement");
        }

        AppUser dsi= trouverUtilisateurParUsername(usernameDsi);

        if(rapport.getTraitant()==null || !rapport.getTraitant().getIdUtilisateur().equals(dsi.getIdUtilisateur())){
            throw new AccessDeniedException("Cette demande est prise en charge par un autre utilisateur DSI");
        }

        if(idSource==null){
            throw new IllegalArgumentException("La source de données est obligatoire");
        }

        if(requeteSql==null || requeteSql.isBlank()){
            throw new IllegalArgumentException("La requete SQL est obligatoire");
        }

        SourceDonnees source=sourceDonneesRepository.findById(idSource).orElseThrow(() ->
                new IllegalArgumentException("Source de données introuvable"));

        rapport.setSourceDonnees(source);
        rapport.setRequeteSql(requeteSql.trim());

        return rapportRepository.saveAndFlush(rapport);

    }


    private void validerDemande(
            String titre,
            String descriptionBesoin,
            String libelleSousMenu
    ) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException(
                    "Le titre est obligatoire."
            );
        }

        String titreNettoye = titre.trim();

        if (titreNettoye.length() > 200) {
            throw new IllegalArgumentException(
                    "Le titre ne doit pas dépasser 200 caractères."
            );
        }

        if (descriptionBesoin == null
                || descriptionBesoin.isBlank()) {
            throw new IllegalArgumentException(
                    "La description du besoin est obligatoire."
            );
        }

        if (libelleSousMenu == null
                || libelleSousMenu.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du sous-menu est obligatoire."
            );
        }

        if (libelleSousMenu.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Le nom du sous-menu ne doit pas dépasser "
                            + "150 caractères."
            );
        }
    }

    private AppUser trouverUtilisateurParUsername(
            String usernameAd
    ) {
        String usernameNormalise =
                normaliserUsername(usernameAd);

        return appUserRepository
                .findByUsernameAdIgnoreCase(
                        usernameNormalise
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Le profil SQL Server de l'utilisateur "
                                        + usernameNormalise
                                        + " est introuvable."
                        )
                );
    }

    private String normaliserUsername(String usernameAd) {

        if (usernameAd == null || usernameAd.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom d'utilisateur est obligatoire."
            );
        }

        String username = usernameAd.trim();

        if (username.contains("\\")) {
            username = username.substring(
                    username.lastIndexOf("\\") + 1
            );
        }

        if (username.contains("@")) {
            username = username.substring(
                    0,
                    username.indexOf("@")
            );
        }

        return username;
    }


    /*methode pour autoriser l'export seulement pour employé qui a demandé export
    * et pour DSI qui a traité*/
    @Transactional(readOnly = true)
    public Rapport trouverRapportExportable(
            Long idRapport,
            String usernameConnecte
    ) {
        Rapport rapport = rapportRepository
                .findById(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rapport introuvable."
                        )
                );

        if (!"DISPONIBLE".equals(rapport.getStatut())) {
            throw new IllegalStateException(
                    "Seul un rapport disponible peut être exporté."
            );
        }

        boolean estDemandeur =
                rapport.getDemandeur() != null
                        && usernameConnecte.equalsIgnoreCase(
                        rapport.getDemandeur()
                                .getUsernameAd()
                );

        boolean estTraitant =
                rapport.getTraitant() != null
                        && usernameConnecte.equalsIgnoreCase(
                        rapport.getTraitant()
                                .getUsernameAd()
                );

        if (!estDemandeur && !estTraitant) {
            throw new SecurityException(
                    "Vous n'êtes pas autorisé à exporter ce rapport."
            );
        }

        return rapport;
    }
}