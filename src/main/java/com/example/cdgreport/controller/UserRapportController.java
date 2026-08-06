package com.example.cdgreport.controller;

import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.service.MenuService;
import com.example.cdgreport.service.RapportService;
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
import com.example.cdgreport.service.FiltreRapportService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


@Controller
public class UserRapportController {

    private final RapportService rapportService;
    private final MenuService menuService;
    private final ObjectMapper objectMapper;
    private final FiltreRapportService filtreRapportService;

    public UserRapportController(
            RapportService rapportService,
            MenuService menuService,
            ObjectMapper objectMapper,
            FiltreRapportService filtreRapportService
    ) {
        this.rapportService = rapportService;
        this.menuService = menuService;
        this.objectMapper = objectMapper;
        this.filtreRapportService =
                filtreRapportService;
    }

    /**
     * Affiche les demandes de l'utilisateur connecté.
     */
    @GetMapping("/user/rapports")
    public String afficherMesRapports(
            Authentication authentication,
            Model model
    ) {
        List<Rapport> rapports =
                rapportService.trouverDemandesUtilisateur(
                        authentication.getName()
                );

        model.addAttribute("rapports", rapports);

        return "user/rapports";
    }

    /**
     * Affiche le formulaire et les menus personnels.
     */
    @GetMapping("/user/rapports/nouveau")
    public String afficherFormulaireCreation(
            Authentication authentication,
            Model model
    ) {
        List<Menu> menus =
                menuService.trouverMenusUtilisateur(
                        authentication.getName()
                );

        model.addAttribute("menus", menus);

        /*
         * Valeur initiale :
         * si l'utilisateur possède déjà des menus,
         * on propose un menu existant.
         * Sinon, on propose la création d'un menu.
         */
        if (!model.containsAttribute("modeMenu")) {

            if (menus.isEmpty()) {
                model.addAttribute(
                        "modeMenu",
                        "NOUVEAU"
                );
            } else {
                model.addAttribute(
                        "modeMenu",
                        "EXISTANT"
                );
            }
        }

        return "user/nouveau-rapport";
    }

    /**
     * Enregistre le rapport, le menu et le sous-menu.
     */
    @PostMapping("/user/rapports")
    public String creerRapport(
            @RequestParam("titre")
            String titre,

            @RequestParam("descriptionBesoin")
            String descriptionBesoin,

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
                    rapportService.creerDemande(
                            authentication.getName(),
                            titre,
                            descriptionBesoin,
                            modeMenu,
                            idMenu,
                            nouveauLibelleMenu,
                            libelleSousMenu
                    );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "La demande « "
                            + rapport.getTitre()
                            + " » a été enregistrée et classée "
                            + "dans vos menus."
            );

            return "redirect:/user/rapports";

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            redirectAttributes.addFlashAttribute(
                    "titre",
                    titre
            );

            redirectAttributes.addFlashAttribute(
                    "descriptionBesoin",
                    descriptionBesoin
            );

            redirectAttributes.addFlashAttribute(
                    "modeMenu",
                    modeMenu
            );

            redirectAttributes.addFlashAttribute(
                    "idMenu",
                    idMenu
            );

            redirectAttributes.addFlashAttribute(
                    "nouveauLibelleMenu",
                    nouveauLibelleMenu
            );

            redirectAttributes.addFlashAttribute(
                    "libelleSousMenu",
                    libelleSousMenu
            );

            return "redirect:/user/rapports/nouveau";
        }
    }

    /**
     * Affiche le détail d'un rapport appartenant
     * à l'utilisateur.
     */
    @GetMapping("/user/rapports/{id}")
    public String afficherDetailRapport(
            @PathVariable("id") Long idRapport,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Rapport rapport =
                    rapportService.trouverDemandeUtilisateur(
                            idRapport,
                            authentication.getName()
                    );

            List<LinkedHashMap<String, Object>> resultatLignes =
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
                                            List<LinkedHashMap<String, Object>>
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
                    "resultatColonnes",
                    resultatColonnes
            );

            model.addAttribute(
                    "resultatLignes",
                    resultatLignes
            );

            long nombreFiltresActifs =
                    filtreRapportService
                            .compterFiltresActifs(
                                    idRapport
                            );

            model.addAttribute(
                    "nombreFiltresActifs",
                    nombreFiltresActifs
            );

            return "user/detail-rapport";

        } catch (
                IllegalArgumentException
                | IllegalStateException
                | AccessDeniedException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/user/rapports";
        }
    }
}