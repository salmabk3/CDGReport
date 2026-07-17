package com.example.cdgreport.controller;

import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.entity.SourceDonnees;
import com.example.cdgreport.service.MenuService;
import com.example.cdgreport.service.RapportExecutionService;
import com.example.cdgreport.service.RapportService;
import com.example.cdgreport.service.SourceDonneesService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@Controller
public class AdminRapportController {

    private final RapportService rapportService;
    private final SourceDonneesService sourceDonneesService;
    private final RapportExecutionService rapportExecutionService;
    private final MenuService menuService;
    private final ObjectMapper objectMapper;

    public AdminRapportController(
            RapportService rapportService,
            SourceDonneesService sourceDonneesService,
            RapportExecutionService rapportExecutionService,
            MenuService menuService,
            ObjectMapper objectMapper
    ) {
        this.rapportService = rapportService;
        this.sourceDonneesService = sourceDonneesService;
        this.rapportExecutionService = rapportExecutionService;
        this.menuService = menuService;
        this.objectMapper = objectMapper;
    }

    /**
     * Affiche toutes les demandes de rapport
     * dans l'espace DSI.
     */
    @GetMapping("/admin/rapports")
    public String afficherToutesLesDemandes(
            Model model
    ) {
        List<Rapport> rapports =
                rapportService.trouverToutesLesDemandes();

        model.addAttribute(
                "rapports",
                rapports
        );

        return "admin/rapports";
    }

    /**
     * Affiche le détail d'une demande.
     */
    @GetMapping("/admin/rapports/{id}")
    public String afficherDetailDemande(
            @PathVariable("id") Long idRapport,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Rapport rapport =
                    rapportService.trouverRapportPourDsi(
                            idRapport
                    );

            List<SourceDonnees> sources =
                    sourceDonneesService
                            .trouverToutesLesSources();

            List<Menu> menusDsi =
                    menuService.trouverMenusUtilisateur(
                            authentication.getName()
                    );

            List<LinkedHashMap<String, Object>>
                    resultatLignes =
                    new ArrayList<>();

            List<String> resultatColonnes =
                    new ArrayList<>();

            if (rapport.getResultatDonnees() != null
                    && !rapport.getResultatDonnees().isBlank()) {

                try {
                    resultatLignes =
                            objectMapper.readValue(
                                    rapport.getResultatDonnees(),
                                    new TypeReference<
                                            List<
                                                    LinkedHashMap<
                                                            String,
                                                            Object
                                                            >
                                                    >
                                            >() {
                                    }
                            );

                    if (!resultatLignes.isEmpty()) {
                        resultatColonnes =
                                new ArrayList<>(
                                        resultatLignes
                                                .get(0)
                                                .keySet()
                                );
                    }

                } catch (Exception exception) {
                    throw new IllegalStateException(
                            "Impossible de lire le résultat du rapport.",
                            exception
                    );
                }
            }

            model.addAttribute(
                    "rapport",
                    rapport
            );

            model.addAttribute(
                    "sources",
                    sources
            );

            model.addAttribute(
                    "menusDsi",
                    menusDsi
            );

            model.addAttribute(
                    "resultatColonnes",
                    resultatColonnes
            );

            model.addAttribute(
                    "resultatLignes",
                    resultatLignes
            );

            return "admin/detail-rapport";

        } catch (
                IllegalArgumentException
                | IllegalStateException
                | AccessDeniedException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/admin/rapports";
        }
    }

    /**
     * Permet à la DSI connectée
     * de prendre une demande en charge.
     */
    @PostMapping(
            "/admin/rapports/{id}/prendre-en-charge"
    )
    public String prendreEnCharge(
            @PathVariable("id") Long idRapport,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Rapport rapport =
                    rapportService.prendreEnCharge(
                            idRapport,
                            authentication.getName()
                    );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "La demande « "
                            + rapport.getTitre()
                            + " » est maintenant prise en charge."
            );

        } catch (
                IllegalArgumentException
                | IllegalStateException
                | AccessDeniedException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/rapports/"
                + idRapport;
    }

    /**
     * Enregistre la source et la requête SQL
     * sans exécuter le rapport.
     */
    @PostMapping(
            "/admin/rapports/{id}/configuration"
    )
    public String enregistrerConfiguration(
            @PathVariable("id") Long idRapport,

            @RequestParam("idSource")
            Long idSource,

            @RequestParam("requeteSql")
            String requeteSql,

            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            rapportService.enregistrerConfiguration(
                    idRapport,
                    idSource,
                    requeteSql,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "La configuration du rapport a été enregistrée."
            );

        } catch (
                IllegalArgumentException
                | IllegalStateException
                | AccessDeniedException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/rapports/"
                + idRapport;
    }

    /**
     * Exécute et classe le rapport
     * dans les menus de la DSI.
     */
    @PostMapping("/admin/rapports/{id}/executer")
    public String executerRapport(
            @PathVariable("id") Long idRapport,

            @RequestParam("idSource")
            Long idSource,

            @RequestParam("requeteSql")
            String requeteSql,

            @RequestParam("modeMenu")
            String modeMenu,

            @RequestParam(
                    value = "idMenu",
                    required = false
            )
            Long idMenu,

            @RequestParam(
                    value = "nouveauLibelleMenu",
                    required = false
            )
            String nouveauLibelleMenu,

            @RequestParam("libelleSousMenu")
            String libelleSousMenu,

            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Rapport rapport =
                    rapportExecutionService
                            .executerEtClasserRapport(
                                    idRapport,
                                    idSource,
                                    requeteSql,
                                    modeMenu,
                                    idMenu,
                                    nouveauLibelleMenu,
                                    libelleSousMenu,
                                    authentication.getName()
                            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Le rapport « "
                            + rapport.getTitre()
                            + " » a été exécuté et classé "
                            + "dans vos menus DSI."
            );

        } catch (
                IllegalArgumentException
                | IllegalStateException
                | AccessDeniedException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

        } catch (Exception exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Une erreur est survenue pendant "
                            + "l'exécution de la requête."
            );
        }

        return "redirect:/admin/rapports/"
                + idRapport;
    }

    /**
     * Teste la connexion à une source JDBC.
     *
     * Lorsque aucune source n'est choisie,
     * idSource vaut null et un message est affiché
     * sous la liste au lieu d'une erreur HTTP 400.
     */
    @PostMapping(
            "/admin/rapports/{id}/tester-connexion"
    )
    public String testerConnexionSource(
            @PathVariable("id") Long idRapport,

            @RequestParam(
                    value = "idSource",
                    required = false
            )
            Long idSource,

            RedirectAttributes redirectAttributes
    ) {
        try {
            if (idSource == null) {
                throw new IllegalArgumentException(
                        "Veuillez sélectionner une source "
                                + "avant de tester la connexion."
                );
            }

            String message =
                    rapportExecutionService
                            .testerConnexion(
                                    idSource
                            );

            redirectAttributes.addFlashAttribute(
                    "connectionSuccessMessage",
                    message
            );

            redirectAttributes.addFlashAttribute(
                    "testedSourceId",
                    idSource
            );

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "connectionErrorMessage",
                    exception.getMessage()
            );

            if (idSource != null) {
                redirectAttributes.addFlashAttribute(
                        "testedSourceId",
                        idSource
                );
            }
        }

        return "redirect:/admin/rapports/"
                + idRapport;
    }
}