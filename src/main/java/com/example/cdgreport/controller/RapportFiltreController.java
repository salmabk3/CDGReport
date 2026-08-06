package com.example.cdgreport.controller;

import com.example.cdgreport.entity.FiltreRapport;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.RapportRepository;
import com.example.cdgreport.service.FiltreRapportService;
import com.example.cdgreport.service.RapportExecutionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.example.cdgreport.service.RapportExportService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/rapports/{idRapport}/filtrer")
public class RapportFiltreController {

    private final RapportRepository rapportRepository;
    private final FiltreRapportService filtreRapportService;
    private final RapportExecutionService rapportExecutionService;
    private final ObjectMapper objectMapper;
    private final RapportExportService rapportExportService;

    public RapportFiltreController(
            RapportRepository rapportRepository,
            FiltreRapportService filtreRapportService,
            RapportExecutionService rapportExecutionService,
            ObjectMapper objectMapper,
            RapportExportService rapportExportService
    ) {
        this.rapportRepository =
                rapportRepository;

        this.filtreRapportService =
                filtreRapportService;

        this.rapportExecutionService =
                rapportExecutionService;

        this.objectMapper =
                objectMapper;
        this.rapportExportService =
                rapportExportService;
    }

    /**
     * Affiche le formulaire dynamique
     * des filtres du rapport.
     */
    @GetMapping
    public String afficherFormulaireFiltres(
            @PathVariable("idRapport")
            Long idRapport,

            Model model,

            RedirectAttributes redirectAttributes
    ) {

        try {

            Rapport rapport =
                    trouverRapportDisponible(
                            idRapport
                    );

            List<FiltreRapport> filtres =
                    filtreRapportService
                            .trouverFiltresActifs(
                                    idRapport
                            );

            Map<Long, List<String>> valeursListes =
                    construireValeursListes(
                            filtres
                    );

            Map<String, String> valeursSaisies =
                    construireValeursParDefaut(
                            filtres
                    );

            ajouterDonneesCommunes(
                    model,
                    rapport,
                    filtres,
                    valeursListes,
                    valeursSaisies
            );

            model.addAttribute(
                    "resultatExecute",
                    false
            );

            model.addAttribute(
                    "resultatLignes",
                    List.of()
            );

            model.addAttribute(
                    "resultatColonnes",
                    List.of()
            );

            return "rapports/rapport-filtre";

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );

            return "redirect:/";
        }
    }
    @PostMapping("/export/csv")
    public ResponseEntity<byte[]> exporterRapportFiltreCsv(
            @PathVariable("idRapport")
            Long idRapport,

            @RequestParam
            Map<String, String> parametres
    ) {

        Rapport rapport =
                trouverRapportDisponible(
                        idRapport
                );

        List<FiltreRapport> filtres =
                filtreRapportService
                        .trouverFiltresActifs(
                                idRapport
                        );

        Map<String, String> valeursFiltres =
                extraireValeursFiltres(
                        filtres,
                        parametres
                );

        List<Map<String, Object>> lignes =
                rapportExecutionService
                        .executerRapportFiltre(
                                idRapport,
                                valeursFiltres
                        );

        byte[] contenu =
                rapportExportService
                        .exporterCsv(
                                rapport,
                                lignes
                        );

        String nomFichier =
                construireNomFichier(
                        rapport,
                        "csv"
                );

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + nomFichier
                                + "\""
                )
                .contentType(
                        new MediaType(
                                "text",
                                "csv",
                                StandardCharsets.UTF_8
                        )
                )
                .body(
                        contenu
                );
    }

    @PostMapping("/export/excel")
    public ResponseEntity<byte[]> exporterRapportFiltreExcel(
            @PathVariable("idRapport")
            Long idRapport,

            @RequestParam
            Map<String, String> parametres
    ) {

        Rapport rapport =
                trouverRapportDisponible(
                        idRapport
                );

        List<FiltreRapport> filtres =
                filtreRapportService
                        .trouverFiltresActifs(
                                idRapport
                        );

        Map<String, String> valeursFiltres =
                extraireValeursFiltres(
                        filtres,
                        parametres
                );

        List<Map<String, Object>> lignes =
                rapportExecutionService
                        .executerRapportFiltre(
                                idRapport,
                                valeursFiltres
                        );

        byte[] contenu =
                rapportExportService
                        .exporterExcel(
                                rapport,
                                lignes
                        );

        String nomFichier =
                construireNomFichier(
                        rapport,
                        "xlsx"
                );

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + nomFichier
                                + "\""
                )
                .contentType(
                        MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                )
                .body(
                        contenu
                );
    }
    @PostMapping("/export/pdf")
    public ResponseEntity<byte[]> exporterRapportFiltrePdf(
            @PathVariable("idRapport")
            Long idRapport,

            @RequestParam
            Map<String, String> parametres
    ) {

        Rapport rapport =
                trouverRapportDisponible(
                        idRapport
                );

        List<FiltreRapport> filtres =
                filtreRapportService
                        .trouverFiltresActifs(
                                idRapport
                        );

        Map<String, String> valeursFiltres =
                extraireValeursFiltres(
                        filtres,
                        parametres
                );

        List<Map<String, Object>> lignes =
                rapportExecutionService
                        .executerRapportFiltre(
                                idRapport,
                                valeursFiltres
                        );

        byte[] contenu =
                rapportExportService
                        .exporterPdf(
                                rapport,
                                lignes
                        );

        String nomFichier =
                construireNomFichier(
                        rapport,
                        "pdf"
                );

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + nomFichier
                                + "\""
                )
                .contentType(
                        MediaType.APPLICATION_PDF
                )
                .body(
                        contenu
                );
    }
    private String construireNomFichier(
            Rapport rapport,
            String extension
    ) {

        String titre =
                rapport.getTitre();

        if (
                titre == null
                        || titre.isBlank()
        ) {
            titre = "rapport";
        }

        String titreNormalise =
                Normalizer.normalize(
                                titre,
                                Normalizer.Form.NFD
                        )
                        .replaceAll(
                                "\\p{M}",
                                ""
                        )
                        .toLowerCase()
                        .replaceAll(
                                "[^a-z0-9]+",
                                "-"
                        )
                        .replaceAll(
                                "^-|-$",
                                ""
                        );

        if (titreNormalise.isBlank()) {
            titreNormalise = "rapport";
        }

        return titreNormalise
                + "-filtre."
                + extension;
    }

    /**
     * Reçoit les valeurs du formulaire,
     * exécute la requête paramétrée
     * et affiche le résultat filtré.
     */
    @PostMapping("/executer")
    public String executerRapportFiltre(
            @PathVariable("idRapport")
            Long idRapport,

            @RequestParam
            Map<String, String> parametres,

            Model model
    ) {

        Rapport rapport =
                trouverRapportDisponible(
                        idRapport
                );

        List<FiltreRapport> filtres =
                filtreRapportService
                        .trouverFiltresActifs(
                                idRapport
                        );

        Map<Long, List<String>> valeursListes =
                construireValeursListes(
                        filtres
                );

        Map<String, String> valeursSaisies =
                extraireValeursFiltres(
                        filtres,
                        parametres
                );

        ajouterDonneesCommunes(
                model,
                rapport,
                filtres,
                valeursListes,
                valeursSaisies
        );

        try {

            List<Map<String, Object>> resultatLignes =
                    rapportExecutionService
                            .executerRapportFiltre(
                                    idRapport,
                                    valeursSaisies
                            );

            List<String> resultatColonnes =
                    extraireColonnes(
                            resultatLignes
                    );

            model.addAttribute(
                    "resultatLignes",
                    resultatLignes
            );

            model.addAttribute(
                    "resultatColonnes",
                    resultatColonnes
            );

            model.addAttribute(
                    "nombreLignes",
                    resultatLignes.size()
            );

            model.addAttribute(
                    "resultatExecute",
                    true
            );

            return "rapports/rapport-filtre";

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {

            model.addAttribute(
                    "messageErreur",
                    exception.getMessage()
            );

            model.addAttribute(
                    "resultatExecute",
                    false
            );

            model.addAttribute(
                    "resultatLignes",
                    List.of()
            );

            model.addAttribute(
                    "resultatColonnes",
                    List.of()
            );

            return "rapports/rapport-filtre";
        }
    }

    /**
     * Recherche un rapport disponible.
     */
    private Rapport trouverRapportDisponible(
            Long idRapport
    ) {

        if (idRapport == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du rapport est obligatoire."
            );
        }

        Rapport rapport =
                rapportRepository
                        .findDetailByIdRapport(
                                idRapport
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Rapport introuvable."
                                )
                        );

        if (
                !"DISPONIBLE".equalsIgnoreCase(
                        rapport.getStatut()
                )
        ) {
            throw new IllegalStateException(
                    "Ce rapport n'est pas encore disponible."
            );
        }

        return rapport;
    }

    /**
     * Prépare les valeurs proposées
     * pour les filtres de type LISTE.
     */
    private Map<Long, List<String>>
    construireValeursListes(
            List<FiltreRapport> filtres
    ) {

        Map<Long, List<String>> valeursListes =
                new LinkedHashMap<>();

        for (FiltreRapport filtre : filtres) {

            if (
                    !"LISTE".equalsIgnoreCase(
                            filtre.getTypeFiltre()
                    )
            ) {
                continue;
            }

            List<String> valeurs =
                    convertirValeursPossibles(
                            filtre
                    );

            valeursListes.put(
                    filtre.getIdFiltre(),
                    valeurs
            );
        }

        return valeursListes;
    }

    /**
     * Convertit le JSON enregistré dans
     * valeursPossibles en liste Java.
     */
    private List<String> convertirValeursPossibles(
            FiltreRapport filtre
    ) {

        String valeursPossibles =
                filtre.getValeursPossibles();

        if (
                valeursPossibles == null
                        || valeursPossibles.isBlank()
        ) {
            return List.of();
        }

        try {

            return objectMapper.readValue(
                    valeursPossibles,
                    new TypeReference<List<String>>() {
                    }
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Les valeurs possibles du filtre « "
                            + filtre.getLibelleFiltre()
                            + " » possèdent un format JSON invalide.",
                    exception
            );
        }
    }

    /**
     * Prépare les valeurs affichées
     * lors de la première ouverture.
     */
    private Map<String, String>
    construireValeursParDefaut(
            List<FiltreRapport> filtres
    ) {

        Map<String, String> valeurs =
                new LinkedHashMap<>();

        for (FiltreRapport filtre : filtres) {

            String valeurParDefaut =
                    filtre.getValeurParDefaut();

            valeurs.put(
                    filtre.getNomParametre(),
                    valeurParDefaut == null
                            ? ""
                            : valeurParDefaut
            );
        }

        return valeurs;
    }

    /**
     * Conserve uniquement les paramètres
     * correspondant réellement aux filtres.
     */
    private Map<String, String>
    extraireValeursFiltres(
            List<FiltreRapport> filtres,
            Map<String, String> parametres
    ) {

        Map<String, String> valeursFiltres =
                new LinkedHashMap<>();

        for (FiltreRapport filtre : filtres) {

            String nomParametre =
                    filtre.getNomParametre();

            String valeur =
                    parametres.get(
                            nomParametre
                    );

            valeursFiltres.put(
                    nomParametre,
                    valeur == null
                            ? ""
                            : valeur.trim()
            );
        }

        return valeursFiltres;
    }

    /**
     * Récupère toutes les colonnes retournées
     * par la requête en conservant leur ordre.
     */
    private List<String> extraireColonnes(
            List<Map<String, Object>> lignes
    ) {

        if (
                lignes == null
                        || lignes.isEmpty()
        ) {
            return List.of();
        }

        Set<String> colonnes =
                new LinkedHashSet<>();

        for (Map<String, Object> ligne : lignes) {

            colonnes.addAll(
                    ligne.keySet()
            );
        }

        return new ArrayList<>(
                colonnes
        );
    }

    /**
     * Ajoute les données communes
     * au formulaire et au résultat.
     */
    private void ajouterDonneesCommunes(
            Model model,
            Rapport rapport,
            List<FiltreRapport> filtres,
            Map<Long, List<String>> valeursListes,
            Map<String, String> valeursSaisies
    ) {

        model.addAttribute(
                "rapport",
                rapport
        );

        model.addAttribute(
                "filtres",
                filtres
        );

        model.addAttribute(
                "valeursListes",
                valeursListes
        );

        model.addAttribute(
                "valeursSaisies",
                valeursSaisies
        );
    }
}