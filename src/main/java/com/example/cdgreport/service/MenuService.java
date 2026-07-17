package com.example.cdgreport.service;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.entity.SousMenu;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.MenuRepository;
import com.example.cdgreport.repository.SousMenuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuService {

    private final MenuRepository menuRepository;
    private final SousMenuRepository sousMenuRepository;
    private final AppUserRepository appUserRepository;

    public MenuService(
            MenuRepository menuRepository,
            SousMenuRepository sousMenuRepository,
            AppUserRepository appUserRepository
    ) {
        this.menuRepository = menuRepository;
        this.sousMenuRepository = sousMenuRepository;
        this.appUserRepository = appUserRepository;
    }

    /**
     * Retourne les menus personnels de l'utilisateur.
     * Utilisé dans le formulaire de création d'une demande.
     */
    @Transactional(readOnly = true)
    public List<Menu> trouverMenusUtilisateur(String usernameAd) {

        AppUser utilisateur = trouverUtilisateur(usernameAd);

        return menuRepository
                .findByProprietaireOrderByLibelleMenuAsc(utilisateur);
    }

    /**
     * Retourne les menus avec leurs sous-menus et rapports.
     * Utilisé dans la sidebar.
     */
    @Transactional(readOnly = true)
    public List<Menu> trouverNavigationUtilisateur(String usernameAd) {

        AppUser utilisateur = trouverUtilisateur(usernameAd);

        return menuRepository
                .trouverNavigationUtilisateur(utilisateur);
    }

    /**
     * Retourne un menu existant appartenant à l'utilisateur
     * ou crée un nouveau menu.
     */
    @Transactional
    public Menu trouverOuCreerMenu(
            String usernameAd,
            String modeMenu,
            Long idMenu,
            String nouveauLibelleMenu
    ) {
        AppUser utilisateur = trouverUtilisateur(usernameAd);

        if (modeMenu == null || modeMenu.isBlank()) {
            throw new IllegalArgumentException(
                    "Veuillez choisir un mode de classement."
            );
        }

        String mode = modeMenu.trim().toUpperCase();

        if ("EXISTANT".equals(mode)) {

            if (idMenu == null) {
                throw new IllegalArgumentException(
                        "Veuillez sélectionner un menu existant."
                );
            }

            return menuRepository
                    .findByIdMenuAndProprietaire(idMenu, utilisateur)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Menu introuvable ou accès interdit."
                            )
                    );
        }

        if ("NOUVEAU".equals(mode)) {

            String libelle = validerLibelle(
                    nouveauLibelleMenu,
                    "Le nom du nouveau menu"
            );

            boolean existe =
                    menuRepository
                            .existsByProprietaireAndLibelleMenuIgnoreCase(
                                    utilisateur,
                                    libelle
                            );

            if (existe) {
                throw new IllegalArgumentException(
                        "Vous possédez déjà un menu portant ce nom."
                );
            }

            Menu menu = new Menu();
            menu.setLibelleMenu(libelle);
            menu.setProprietaire(utilisateur);

            return menuRepository.save(menu);
        }

        throw new IllegalArgumentException(
                "Mode de classement invalide."
        );
    }

    /**
     * Crée un sous-menu associé au rapport.
     */
    @Transactional
    public SousMenu creerSousMenu(
            String usernameAd,
            Menu menu,
            String libelleSousMenu,
            Rapport rapport
    ) {
        if (menu == null) {
            throw new IllegalArgumentException(
                    "Le menu est obligatoire."
            );
        }

        if (rapport == null || rapport.getIdRapport() == null) {
            throw new IllegalArgumentException(
                    "Le rapport doit être enregistré avant le sous-menu."
            );
        }

        AppUser utilisateur = trouverUtilisateur(usernameAd);

        Menu menuUtilisateur = menuRepository
                .findByIdMenuAndProprietaire(
                        menu.getIdMenu(),
                        utilisateur
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Menu introuvable ou accès interdit."
                        )
                );

        String libelle = validerLibelle(
                libelleSousMenu,
                "Le nom du sous-menu"
        );

        boolean nomExiste =
                sousMenuRepository
                        .existsByMenuAndLibelleSousMenuIgnoreCase(
                                menuUtilisateur,
                                libelle
                        );

        if (nomExiste) {
            throw new IllegalArgumentException(
                    "Ce menu contient déjà un sous-menu portant ce nom."
            );
        }

        boolean rapportDejaClasse =
                sousMenuRepository.existsByMenuAndRapport(
                        menuUtilisateur,
                        rapport
                );

        if (rapportDejaClasse) {
            throw new IllegalArgumentException(
                    "Ce rapport est déjà classé dans ce menu."
            );
        }

        SousMenu sousMenu = new SousMenu();
        sousMenu.setLibelleSousMenu(libelle);
        sousMenu.setMenu(menuUtilisateur);
        sousMenu.setRapport(rapport);

        return sousMenuRepository.save(sousMenu);
    }

    private AppUser trouverUtilisateur(String usernameAd) {

        String username = normaliserUsername(usernameAd);

        return appUserRepository
                .findByUsernameAdIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Profil utilisateur introuvable : "
                                        + username
                        )
                );
    }

    private String validerLibelle(
            String libelle,
            String nomChamp
    ) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException(
                    nomChamp + " est obligatoire."
            );
        }

        String valeur = libelle.trim();

        if (valeur.length() > 150) {
            throw new IllegalArgumentException(
                    nomChamp
                            + " ne doit pas dépasser 150 caractères."
            );
        }

        return valeur;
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
}