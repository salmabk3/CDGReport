package com.example.cdgreport.controller;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.PartageRapport;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.RapportRepository;
import com.example.cdgreport.service.PartageRapportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@Controller
@RequestMapping("/shared-reports")
public class SharedReportController {

    private final PartageRapportService partageRapportService;
    private final AppUserRepository appUserRepository;
    private final RapportRepository rapportRepository;
    private final JsonMapper jsonMapper;

    public SharedReportController(
            PartageRapportService partageRapportService,
            AppUserRepository appUserRepository,
            RapportRepository rapportRepository,
            JsonMapper jsonMapper
    ) {
        this.partageRapportService =
                partageRapportService;

        this.appUserRepository =
                appUserRepository;

        this.rapportRepository =
                rapportRepository;

        this.jsonMapper =
                jsonMapper;
    }

    /**
     * Convertit le résultat JSON enregistré
     * dans le rapport en liste de lignes.
     */
    private List<LinkedHashMap<String, Object>>
    convertirResultatJson(
            String resultatJson
    ) {

        if (
                resultatJson == null
                        || resultatJson.isBlank()
        ) {
            return List.of();
        }

        try {

            return jsonMapper.readValue(
                    resultatJson,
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

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Le résultat du rapport possède un format JSON invalide.",
                    exception
            );
        }
    }

    /**
     * Prépare les valeurs du tableau dans
     * le même ordre que les colonnes.
     */
    private List<List<Object>> preparerValeursResultat(
            List<LinkedHashMap<String, Object>> lignesResultat,
            List<String> colonnesResultat
    ) {

        List<List<Object>> valeursResultat =
                new ArrayList<>();

        for (
                LinkedHashMap<String, Object> ligne
                : lignesResultat
        ) {

            List<Object> valeursLigne =
                    new ArrayList<>();

            for (String colonne : colonnesResultat) {

                valeursLigne.add(
                        ligne.get(colonne)
                );
            }

            valeursResultat.add(
                    valeursLigne
            );
        }

        return valeursResultat;
    }

    /**
     * Affiche les rapports partagés
     * avec l'utilisateur connecté.
     */
    @GetMapping
    public String afficherRapportsPartagesAvecMoi(
            Authentication authentication,
            Model model
    ) {

        String usernameAd =
                authentication.getName();

        List<PartageRapport> partages =
                partageRapportService
                        .trouverRapportsPartagesAvecMoi(
                                usernameAd
                        );

        model.addAttribute(
                "partages",
                partages
        );

        model.addAttribute(
                "usernameConnecte",
                usernameAd
        );

        return "shared-reports/index";
    }

    /**
     * Affiche les partages réalisés
     * par l'utilisateur connecté.
     */
    @GetMapping("/sent")
    public String afficherMesPartages(
            Authentication authentication,
            Model model
    ) {

        String usernameAd =
                authentication.getName();

        AppUser utilisateurConnecte =
                appUserRepository
                        .findByUsernameAdIgnoreCase(
                                usernameAd
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Utilisateur connecté introuvable."
                                )
                        );

        List<PartageRapport> partages =
                partageRapportService
                        .trouverMesPartages(
                                usernameAd
                        );

        /*
         * Liste des utilisateurs pouvant
         * recevoir un rapport.
         *
         * L'utilisateur connecté est exclu.
         */
        List<AppUser> utilisateurs =
                appUserRepository
                        .findAllByOrderByNomAscPrenomAsc()
                        .stream()
                        .filter(utilisateur ->
                                utilisateur.getUsernameAd() != null
                                        && !utilisateur
                                        .getUsernameAd()
                                        .equalsIgnoreCase(
                                                usernameAd
                                        )
                        )
                        .toList();

        /*
         * Rapports disponibles pouvant
         * être partagés.
         */
        List<Rapport> rapportsPartageables;

        if (
                "DSI".equalsIgnoreCase(
                        utilisateurConnecte
                                .getTypeUtilisateur()
                )
        ) {

            rapportsPartageables =
                    rapportRepository
                            .findByStatutAndTraitantUsernameAdOrderByDateResultatDesc(
                                    "DISPONIBLE",
                                    usernameAd
                            );

        } else {

            rapportsPartageables =
                    rapportRepository
                            .findByStatutAndDemandeurUsernameAdOrderByDateResultatDesc(
                                    "DISPONIBLE",
                                    usernameAd
                            );
        }

        model.addAttribute(
                "partages",
                partages
        );

        model.addAttribute(
                "utilisateurs",
                utilisateurs
        );

        model.addAttribute(
                "rapportsPartageables",
                rapportsPartageables
        );

        model.addAttribute(
                "usernameConnecte",
                usernameAd
        );

        return "shared-reports/sent";
    }

    /**
     * Affiche le détail d'un rapport reçu.
     *
     * L'accès est autorisé uniquement
     * lorsqu'un partage actif, consultable
     * et non expiré existe.
     */
    @GetMapping("/{idRapport}")
    public String afficherDetailRapportPartage(
            @PathVariable("idRapport")
            Long idRapport,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes
    ) {

        try {

            String usernameAd =
                    authentication.getName();

            PartageRapport partage =
                    partageRapportService
                            .trouverPartageAutorise(
                                    idRapport,
                                    usernameAd
                            );

            Rapport rapport =
                    partage.getRapport();

            /*
             * Conversion du JSON en lignes.
             */
            List<LinkedHashMap<String, Object>>
                    lignesResultat =
                    convertirResultatJson(
                            rapport.getResultatDonnees()
                    );

            /*
             * Les colonnes sont récupérées
             * depuis la première ligne.
             */
            List<String> colonnesResultat =
                    lignesResultat.isEmpty()
                            ? List.of()
                            : new ArrayList<>(
                            lignesResultat
                            .get(0)
                            .keySet()
                    );

            /*
             * Préparation des valeurs
             * dans le même ordre que les colonnes.
             */
            List<List<Object>> valeursResultat =
                    preparerValeursResultat(
                            lignesResultat,
                            colonnesResultat
                    );

            model.addAttribute(
                    "partage",
                    partage
            );

            model.addAttribute(
                    "rapport",
                    rapport
            );

            model.addAttribute(
                    "autorisationExport",
                    partage.isAutorisationExport()
            );

            model.addAttribute(
                    "lignesResultat",
                    lignesResultat
            );

            model.addAttribute(
                    "colonnesResultat",
                    colonnesResultat
            );

            model.addAttribute(
                    "valeursResultat",
                    valeursResultat
            );

            model.addAttribute(
                    "nombreLignes",
                    lignesResultat.size()
            );

            model.addAttribute(
                    "usernameConnecte",
                    usernameAd
            );

            return "shared-reports/detail";

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );

            return "redirect:/shared-reports";

        } catch (IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    "Le résultat du rapport ne peut pas être affiché."
            );

            return "redirect:/shared-reports";
        }
    }

    /**
     * Accorde à un utilisateur l'accès
     * à un rapport.
     */
    @PostMapping
    public String partagerRapport(
            @RequestParam("idRapport")
            Long idRapport,

            @RequestParam("idDestinataire")
            Long idDestinataire,

            @RequestParam(
                    name = "autorisationExport",
                    defaultValue = "false"
            )
            boolean autorisationExport,

            @RequestParam(
                    name = "dateExpiration",
                    required = false
            )
            @DateTimeFormat(
                    pattern = "yyyy-MM-dd'T'HH:mm"
            )
            LocalDateTime dateExpiration,

            @RequestParam(
                    name = "messagePartage",
                    required = false
            )
            String messagePartage,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            partageRapportService
                    .partagerRapport(
                            idRapport,
                            idDestinataire,
                            authentication.getName(),
                            autorisationExport,
                            dateExpiration,
                            messagePartage
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Le rapport a été partagé avec succès."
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

        return "redirect:/shared-reports/sent";
    }

    /**
     * Retire l'accès à un rapport partagé.
     */
    @PostMapping("/{idPartage}/revoke")
    public String retirerPartage(
            @PathVariable("idPartage")
            Long idPartage,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            partageRapportService
                    .retirerPartage(
                            idPartage,
                            authentication.getName()
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "L'accès au rapport a été retiré."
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

        return "redirect:/shared-reports/sent";
    }

    /**
     * Réactive un partage précédemment retiré.
     */
    @PostMapping("/{idPartage}/reactivate")
    public String reactiverPartage(
            @PathVariable("idPartage")
            Long idPartage,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            partageRapportService
                    .reactiverPartage(
                            idPartage,
                            authentication.getName()
                    );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "L'accès au rapport a été réactivé."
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

        return "redirect:/shared-reports/sent";
    }

    /**
     * Modifie l'autorisation d'export
     * d'un partage existant.
     */
    @PostMapping("/{idPartage}/export-permission")
    public String modifierAutorisationExport(
            @PathVariable("idPartage")
            Long idPartage,

            @RequestParam(
                    name = "autorisationExport",
                    defaultValue = "false"
            )
            boolean autorisationExport,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            partageRapportService
                    .modifierAutorisationExport(
                            idPartage,
                            authentication.getName(),
                            autorisationExport
                    );

            String messageSucces =
                    autorisationExport
                            ? "L'export du rapport a été autorisé."
                            : "L'autorisation d'export a été retirée.";

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    messageSucces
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

        return "redirect:/shared-reports/sent";
    }
}