package com.example.cdgreport.controller;

import com.example.cdgreport.entity.FiltreRapport;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.RapportRepository;
import com.example.cdgreport.service.FiltreRapportService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/rapports/{idRapport}/filtres")
public class AdminFiltreRapportController {

    private final FiltreRapportService filtreRapportService;
    private final RapportRepository rapportRepository;

    public AdminFiltreRapportController(
            FiltreRapportService filtreRapportService,
            RapportRepository rapportRepository
    ) {
        this.filtreRapportService =
                filtreRapportService;

        this.rapportRepository =
                rapportRepository;
    }

    /**
     * Affiche la page de gestion
     * des filtres d'un rapport.
     */
    @GetMapping
    public String afficherFiltres(
            @PathVariable("idRapport")
            Long idRapport,

            Model model,

            RedirectAttributes redirectAttributes
    ) {

        try {

            Rapport rapport =
                    trouverRapport(
                            idRapport
                    );

            List<FiltreRapport> filtres =
                    filtreRapportService
                            .trouverTousLesFiltres(
                                    idRapport
                            );

            model.addAttribute(
                    "rapport",
                    rapport
            );

            model.addAttribute(
                    "filtres",
                    filtres
            );

            model.addAttribute(
                    "filtreForm",
                    new FiltreRapport()
            );

            model.addAttribute(
                    "typesFiltres",
                    List.of(
                            "TEXTE",
                            "NOMBRE",
                            "DATE",
                            "LISTE",
                            "BOOLEEN"
                    )
            );

            return "admin/rapports/filtres";

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );

            return "redirect:/admin/rapports";
        }
    }

    /**
     * Ajoute un nouveau filtre au rapport.
     */
    @PostMapping
    public String ajouterFiltre(
            @PathVariable("idRapport")
            Long idRapport,

            @RequestParam("nomParametre")
            String nomParametre,

            @RequestParam("libelleFiltre")
            String libelleFiltre,

            @RequestParam("typeFiltre")
            String typeFiltre,

            @RequestParam(
                    name = "obligatoire",
                    defaultValue = "false"
            )
            boolean obligatoire,

            @RequestParam("ordreAffichage")
            Integer ordreAffichage,

            @RequestParam(
                    name = "valeurParDefaut",
                    required = false
            )
            String valeurParDefaut,

            @RequestParam(
                    name = "valeursPossibles",
                    required = false
            )
            String valeursPossibles,

            RedirectAttributes redirectAttributes
    ) {

        try {

            filtreRapportService
                    .ajouterFiltre(
                            idRapport,
                            nomParametre,
                            libelleFiltre,
                            typeFiltre,
                            obligatoire,
                            ordreAffichage,
                            valeurParDefaut,
                            valeursPossibles
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Le filtre a été ajouté avec succès."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return redirectionFiltres(
                idRapport
        );
    }

    /**
     * Modifie un filtre existant.
     */
    @PostMapping("/{idFiltre}/modifier")
    public String modifierFiltre(
            @PathVariable("idRapport")
            Long idRapport,

            @PathVariable("idFiltre")
            Long idFiltre,

            @RequestParam("nomParametre")
            String nomParametre,

            @RequestParam("libelleFiltre")
            String libelleFiltre,

            @RequestParam("typeFiltre")
            String typeFiltre,

            @RequestParam(
                    name = "obligatoire",
                    defaultValue = "false"
            )
            boolean obligatoire,

            @RequestParam("ordreAffichage")
            Integer ordreAffichage,

            @RequestParam(
                    name = "valeurParDefaut",
                    required = false
            )
            String valeurParDefaut,

            @RequestParam(
                    name = "valeursPossibles",
                    required = false
            )
            String valeursPossibles,

            RedirectAttributes redirectAttributes
    ) {

        try {

            FiltreRapport filtre =
                    filtreRapportService
                            .trouverParId(
                                    idFiltre
                            );

            verifierAppartenanceRapport(
                    filtre,
                    idRapport
            );

            filtreRapportService
                    .modifierFiltre(
                            idFiltre,
                            nomParametre,
                            libelleFiltre,
                            typeFiltre,
                            obligatoire,
                            ordreAffichage,
                            valeurParDefaut,
                            valeursPossibles
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Le filtre a été modifié avec succès."
            );

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return redirectionFiltres(
                idRapport
        );
    }

    /**
     * Désactive un filtre.
     */
    @PostMapping("/{idFiltre}/desactiver")
    public String desactiverFiltre(
            @PathVariable("idRapport")
            Long idRapport,

            @PathVariable("idFiltre")
            Long idFiltre,

            RedirectAttributes redirectAttributes
    ) {

        try {

            FiltreRapport filtre =
                    filtreRapportService
                            .trouverParId(
                                    idFiltre
                            );

            verifierAppartenanceRapport(
                    filtre,
                    idRapport
            );

            filtreRapportService
                    .desactiverFiltre(
                            idFiltre
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Le filtre a été désactivé."
            );

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return redirectionFiltres(
                idRapport
        );
    }

    /**
     * Réactive un filtre.
     */
    @PostMapping("/{idFiltre}/reactiver")
    public String reactiverFiltre(
            @PathVariable("idRapport")
            Long idRapport,

            @PathVariable("idFiltre")
            Long idFiltre,

            RedirectAttributes redirectAttributes
    ) {

        try {

            FiltreRapport filtre =
                    filtreRapportService
                            .trouverParId(
                                    idFiltre
                            );

            verifierAppartenanceRapport(
                    filtre,
                    idRapport
            );

            filtreRapportService
                    .reactiverFiltre(
                            idFiltre
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Le filtre a été réactivé."
            );

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return redirectionFiltres(
                idRapport
        );
    }

    /**
     * Supprime définitivement un filtre.
     */
    @PostMapping("/{idFiltre}/supprimer")
    public String supprimerFiltre(
            @PathVariable("idRapport")
            Long idRapport,

            @PathVariable("idFiltre")
            Long idFiltre,

            RedirectAttributes redirectAttributes
    ) {

        try {

            FiltreRapport filtre =
                    filtreRapportService
                            .trouverParId(
                                    idFiltre
                            );

            verifierAppartenanceRapport(
                    filtre,
                    idRapport
            );

            filtreRapportService
                    .supprimerFiltre(
                            idFiltre
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Le filtre a été supprimé."
            );

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return redirectionFiltres(
                idRapport
        );
    }

    /**
     * Recherche un rapport.
     */
    private Rapport trouverRapport(
            Long idRapport
    ) {

        if (idRapport == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du rapport est obligatoire."
            );
        }

        return rapportRepository
                .findById(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rapport introuvable."
                        )
                );
    }

    /**
     * Vérifie que le filtre appartient
     * bien au rapport présent dans l'URL.
     */
    private void verifierAppartenanceRapport(
            FiltreRapport filtre,
            Long idRapport
    ) {

        if (
                filtre.getRapport() == null
                        || filtre.getRapport()
                        .getIdRapport() == null
                        || !filtre.getRapport()
                        .getIdRapport()
                        .equals(idRapport)
        ) {
            throw new SecurityException(
                    "Ce filtre n'appartient pas au rapport demandé."
            );
        }
    }

    /**
     * Construit l'URL de redirection
     * vers la gestion des filtres.
     */
    private String redirectionFiltres(
            Long idRapport
    ) {

        return "redirect:/admin/rapports/"
                + idRapport
                + "/filtres";
    }
}