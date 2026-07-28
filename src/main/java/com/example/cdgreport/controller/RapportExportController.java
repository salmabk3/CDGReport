package com.example.cdgreport.controller;

import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.service.RapportExportService;
import com.example.cdgreport.service.RapportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/rapports")
public class RapportExportController {

    private final RapportService rapportService;
    private final RapportExportService rapportExportService;

    public RapportExportController(
            RapportService rapportService,
            RapportExportService rapportExportService
    ) {
        this.rapportService = rapportService;
        this.rapportExportService =
                rapportExportService;
    }

    @GetMapping("/{id}/export/csv")
    public ResponseEntity<byte[]> exporterCsv(
            @PathVariable("id") Long idRapport,
            Authentication authentication
    ) {
        /*
         * Nom de l'utilisateur connecté avec
         * Active Directory.
         */
        String usernameConnecte =
                authentication.getName();

        /*
         * Recherche du rapport et vérification
         * des autorisations.
         */
        Rapport rapport =
                rapportService.trouverRapportExportable(
                        idRapport,
                        usernameConnecte
                );

        /*
         * Transformation du résultat JSON
         * en contenu CSV.
         */
        byte[] contenuCsv =
                rapportExportService.exporterCsv(
                        rapport
                );

        String nomFichier =
                construireNomFichier(rapport);

        MediaType typeCsv =
                new MediaType(
                        "text",
                        "csv",
                        StandardCharsets.UTF_8
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + nomFichier
                                + "\""
                )
                .contentType(typeCsv)
                .contentLength(contenuCsv.length)
                .body(contenuCsv);
    }

    @GetMapping("/{id}/export/excel")
    public ResponseEntity<byte[]> exporterExcel(
            @PathVariable("id") Long idRapport,
            Authentication authentication
    ) {
        String usernameConnecte =
                authentication.getName();

        Rapport rapport =
                rapportService.trouverRapportExportable(
                        idRapport,
                        usernameConnecte
                );

        byte[] contenuExcel =
                rapportExportService.exporterExcel(
                        rapport
                );

        String nomFichier =
                construireNomFichierExcel(rapport);

        MediaType typeExcel =
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + nomFichier
                                + "\""
                )
                .contentType(typeExcel)
                .contentLength(contenuExcel.length)
                .body(contenuExcel);
    }

    /**
     * Télécharge le résultat du rapport au format PDF.
     */
    @GetMapping("/{id}/export/pdf")
    public ResponseEntity<byte[]> exporterPdf(
            @PathVariable("id") Long idRapport,
            Authentication authentication
    ) {
        String usernameConnecte =
                authentication.getName();

        /*
         * Vérifie que le rapport existe, qu’il est
         * disponible et que l’utilisateur peut l’exporter.
         */
        Rapport rapport =
                rapportService.trouverRapportExportable(
                        idRapport,
                        usernameConnecte
                );

        /*
         * Génération du contenu PDF.
         */
        byte[] contenuPdf =
                rapportExportService.exporterPdf(
                        rapport
                );

        String nomFichier =
                construireNomFichierPdf(rapport);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + nomFichier
                                + "\""
                )
                .contentType(
                        MediaType.APPLICATION_PDF
                )
                .contentLength(
                        contenuPdf.length
                )
                .body(contenuPdf);
    }

    /**
     * Construit un nom de fichier PDF sécurisé.
     */
    private String construireNomFichierPdf(
            Rapport rapport
    ) {
        String titre = rapport.getTitre();

        if (titre == null || titre.isBlank()) {
            titre = "rapport";
        }

        String titreSecurise = titre
                .trim()
                .replaceAll(
                        "[^a-zA-Z0-9-_]",
                        "_"
                )
                .replaceAll(
                        "_+",
                        "_"
                );

        /*
         * Évite un nom constitué uniquement
         * de caractères supprimés.
         */
        if (titreSecurise.isBlank()) {
            titreSecurise = "rapport";
        }

        return titreSecurise
                + "-"
                + rapport.getIdRapport()
                + ".pdf";
    }

    private String construireNomFichierExcel(
            Rapport rapport
    ) {
        String titre = rapport.getTitre();

        if (titre == null || titre.isBlank()) {
            titre = "rapport";
        }

        String titreSecurise = titre
                .trim()
                .replaceAll(
                        "[^a-zA-Z0-9-_]",
                        "_"
                )
                .replaceAll(
                        "_+",
                        "_"
                );

        return titreSecurise
                + "-"
                + rapport.getIdRapport()
                + ".xlsx";
    }

    private String construireNomFichier(
            Rapport rapport
    ) {
        String titre = rapport.getTitre();

        if (titre == null || titre.isBlank()) {
            titre = "rapport";
        }

        /*
         * Remplace les caractères problématiques
         * pour obtenir un nom de fichier valide.
         */
        String titreSecurise = titre
                .trim()
                .replaceAll(
                        "[^a-zA-Z0-9-_]",
                        "_"
                )
                .replaceAll(
                        "_+",
                        "_"
                );

        return titreSecurise
                + "-"
                + rapport.getIdRapport()
                + ".csv";
    }
}