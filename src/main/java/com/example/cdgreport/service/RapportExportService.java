package com.example.cdgreport.service;

import com.example.cdgreport.entity.Rapport;

import org.springframework.stereotype.Service;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/* Apache POI */
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/* OpenPDF */
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RapportExportService {

    private final ObjectMapper objectMapper;

    public RapportExportService(
            ObjectMapper objectMapper
    ) {
        this.objectMapper = objectMapper;
    }

    /* =====================================================
       EXPORT DU RÉSULTAT ENREGISTRÉ DANS LE RAPPORT
       ===================================================== */

    public byte[] exporterCsv(
            Rapport rapport
    ) {

        List<LinkedHashMap<String, Object>> lignes =
                lireResultatJson(
                        rapport
                );

        return exporterCsvDepuisLignes(
                lignes
        );
    }

    public byte[] exporterExcel(
            Rapport rapport
    ) {

        List<LinkedHashMap<String, Object>> lignes =
                lireResultatJson(
                        rapport
                );

        return exporterExcelDepuisLignes(
                lignes
        );
    }

    public byte[] exporterPdf(
            Rapport rapport
    ) {

        List<LinkedHashMap<String, Object>> lignes =
                lireResultatJson(
                        rapport
                );

        return exporterPdfDepuisLignes(
                rapport,
                lignes
        );
    }

    /* =====================================================
       EXPORT DU RÉSULTAT FILTRÉ
       ===================================================== */

    public byte[] exporterCsv(
            Rapport rapport,
            List<Map<String, Object>> lignes
    ) {

        verifierRapport(
                rapport
        );

        List<LinkedHashMap<String, Object>> lignesConverties =
                convertirLignes(
                        lignes
                );

        return exporterCsvDepuisLignes(
                lignesConverties
        );
    }

    public byte[] exporterExcel(
            Rapport rapport,
            List<Map<String, Object>> lignes
    ) {

        verifierRapport(
                rapport
        );

        List<LinkedHashMap<String, Object>> lignesConverties =
                convertirLignes(
                        lignes
                );

        return exporterExcelDepuisLignes(
                lignesConverties
        );
    }

    public byte[] exporterPdf(
            Rapport rapport,
            List<Map<String, Object>> lignes
    ) {

        verifierRapport(
                rapport
        );

        List<LinkedHashMap<String, Object>> lignesConverties =
                convertirLignes(
                        lignes
                );

        return exporterPdfDepuisLignes(
                rapport,
                lignesConverties
        );
    }

    /* =====================================================
       CSV
       ===================================================== */

    private byte[] exporterCsvDepuisLignes(
            List<LinkedHashMap<String, Object>> lignes
    ) {

        verifierLignes(
                lignes
        );

        List<String> colonnes =
                extraireColonnes(
                        lignes
                );

        StringBuilder csv =
                new StringBuilder();

        String ligneEntete =
                colonnes
                        .stream()
                        .map(this::echapperValeurCsv)
                        .collect(
                                Collectors.joining(";")
                        );

        csv.append(
                ligneEntete
        );

        csv.append(
                System.lineSeparator()
        );

        for (
                Map<String, Object> ligne
                : lignes
        ) {

            String ligneCsv =
                    colonnes
                            .stream()
                            .map(colonne -> {

                                Object valeur =
                                        ligne.get(
                                                colonne
                                        );

                                String valeurTexte =
                                        Objects.toString(
                                                valeur,
                                                ""
                                        );

                                return echapperValeurCsv(
                                        valeurTexte
                                );
                            })
                            .collect(
                                    Collectors.joining(";")
                            );

            csv.append(
                    ligneCsv
            );

            csv.append(
                    System.lineSeparator()
            );
        }

        String contenuAvecBom =
                "\uFEFF" + csv;

        return contenuAvecBom.getBytes(
                StandardCharsets.UTF_8
        );
    }

    /* =====================================================
       EXCEL
       ===================================================== */

    private byte[] exporterExcelDepuisLignes(
            List<LinkedHashMap<String, Object>> lignes
    ) {

        verifierLignes(
                lignes
        );

        List<String> colonnes =
                extraireColonnes(
                        lignes
                );

        try (
                Workbook workbook =
                        new XSSFWorkbook();

                ByteArrayOutputStream outputStream =
                        new ByteArrayOutputStream()
        ) {

            Sheet feuille =
                    workbook.createSheet(
                            "Rapport"
                    );

            Font policeEntete =
                    workbook.createFont();

            policeEntete.setBold(
                    true
            );

            CellStyle styleEntete =
                    workbook.createCellStyle();

            styleEntete.setFont(
                    policeEntete
            );

            Row ligneEntete =
                    feuille.createRow(
                            0
                    );

            for (
                    int index = 0;
                    index < colonnes.size();
                    index++
            ) {

                Cell cellule =
                        ligneEntete.createCell(
                                index
                        );

                cellule.setCellValue(
                        colonnes.get(index)
                );

                cellule.setCellStyle(
                        styleEntete
                );
            }

            for (
                    int indexLigne = 0;
                    indexLigne < lignes.size();
                    indexLigne++
            ) {

                Map<String, Object> ligne =
                        lignes.get(
                                indexLigne
                        );

                Row ligneExcel =
                        feuille.createRow(
                                indexLigne + 1
                        );

                for (
                        int indexColonne = 0;
                        indexColonne < colonnes.size();
                        indexColonne++
                ) {

                    String nomColonne =
                            colonnes.get(
                                    indexColonne
                            );

                    Object valeur =
                            ligne.get(
                                    nomColonne
                            );

                    Cell cellule =
                            ligneExcel.createCell(
                                    indexColonne
                            );

                    remplirCelluleExcel(
                            cellule,
                            valeur
                    );
                }
            }

            for (
                    int index = 0;
                    index < colonnes.size();
                    index++
            ) {

                feuille.autoSizeColumn(
                        index
                );

                int largeurActuelle =
                        feuille.getColumnWidth(
                                index
                        );

                int largeurMaximale =
                        50 * 256;

                if (
                        largeurActuelle
                                > largeurMaximale
                ) {

                    feuille.setColumnWidth(
                            index,
                            largeurMaximale
                    );
                }
            }

            workbook.write(
                    outputStream
            );

            return outputStream.toByteArray();

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Impossible de créer le fichier Excel.",
                    exception
            );
        }
    }

    /* =====================================================
       PDF
       ===================================================== */

    private byte[] exporterPdfDepuisLignes(
            Rapport rapport,
            List<LinkedHashMap<String, Object>> lignes
    ) {

        verifierLignes(
                lignes
        );

        List<String> colonnes =
                extraireColonnes(
                        lignes
                );

        try (
                ByteArrayOutputStream outputStream =
                        new ByteArrayOutputStream()
        ) {

            Document document =
                    new Document(
                            PageSize.A4.rotate(),
                            25,
                            25,
                            25,
                            25
                    );

            PdfWriter.getInstance(
                    document,
                    outputStream
            );

            document.open();

            ajouterTitrePdf(
                    document,
                    rapport
            );

            ajouterInformationsPdf(
                    document,
                    rapport,
                    lignes.size()
            );

            ajouterTableauPdf(
                    document,
                    colonnes,
                    lignes
            );

            document.close();

            return outputStream.toByteArray();

        } catch (
                DocumentException
                | IOException exception
        ) {

            throw new IllegalStateException(
                    "Impossible de créer le fichier PDF.",
                    exception
            );
        }
    }

    private void ajouterTitrePdf(
            Document document,
            Rapport rapport
    ) throws DocumentException {

        com.lowagie.text.Font policeTitre =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        18
                );

        String titre =
                rapport.getTitre();

        if (
                titre == null
                        || titre.isBlank()
        ) {
            titre = "Rapport";
        }

        Paragraph paragrapheTitre =
                new Paragraph(
                        titre,
                        policeTitre
                );

        paragrapheTitre.setAlignment(
                Element.ALIGN_CENTER
        );

        paragrapheTitre.setSpacingAfter(
                16
        );

        document.add(
                paragrapheTitre
        );
    }

    private void ajouterInformationsPdf(
            Document document,
            Rapport rapport,
            int nombreLignes
    ) throws DocumentException {

        com.lowagie.text.Font policeInformations =
                FontFactory.getFont(
                        FontFactory.HELVETICA,
                        10
                );

        StringBuilder texteInformations =
                new StringBuilder();

        texteInformations
                .append("Identifiant : ")
                .append(
                        rapport.getIdRapport()
                )
                .append("\n");

        texteInformations
                .append("Statut : ")
                .append(
                        rapport.getStatut()
                )
                .append("\n");

        texteInformations
                .append("Nombre de lignes : ")
                .append(
                        nombreLignes
                );

        if (
                rapport.getDateResultat() != null
        ) {

            texteInformations
                    .append("\n")
                    .append("Date du résultat : ")
                    .append(
                            rapport.getDateResultat()
                    );
        }

        Paragraph informations =
                new Paragraph(
                        texteInformations.toString(),
                        policeInformations
                );

        informations.setSpacingAfter(
                15
        );

        document.add(
                informations
        );
    }

    private void ajouterTableauPdf(
            Document document,
            List<String> colonnes,
            List<LinkedHashMap<String, Object>> lignes
    ) throws DocumentException {

        if (
                colonnes == null
                        || colonnes.isEmpty()
        ) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucune colonne."
            );
        }

        PdfPTable tableau =
                new PdfPTable(
                        colonnes.size()
                );

        tableau.setWidthPercentage(
                100
        );

        tableau.setHeaderRows(
                1
        );

        com.lowagie.text.Font policeEntete =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        8
                );

        com.lowagie.text.Font policeDonnees =
                FontFactory.getFont(
                        FontFactory.HELVETICA,
                        7
                );

        for (
                String colonne
                : colonnes
        ) {

            Phrase texteEntete =
                    new Phrase(
                            Objects.toString(
                                    colonne,
                                    ""
                            ),
                            policeEntete
                    );

            PdfPCell celluleEntete =
                    new PdfPCell(
                            texteEntete
                    );

            celluleEntete.setBackgroundColor(
                    new Color(
                            234,
                            243,
                            249
                    )
            );

            celluleEntete.setPadding(
                    6
            );

            celluleEntete.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            celluleEntete.setVerticalAlignment(
                    Element.ALIGN_MIDDLE
            );

            tableau.addCell(
                    celluleEntete
            );
        }

        for (
                Map<String, Object> ligne
                : lignes
        ) {

            for (
                    String colonne
                    : colonnes
            ) {

                Object valeur =
                        ligne.get(
                                colonne
                        );

                Phrase texteCellule =
                        new Phrase(
                                Objects.toString(
                                        valeur,
                                        ""
                                ),
                                policeDonnees
                        );

                PdfPCell cellule =
                        new PdfPCell(
                                texteCellule
                        );

                cellule.setPadding(
                        5
                );

                cellule.setVerticalAlignment(
                        Element.ALIGN_MIDDLE
                );

                cellule.setHorizontalAlignment(
                        Element.ALIGN_LEFT
                );

                tableau.addCell(
                        cellule
                );
            }
        }

        document.add(
                tableau
        );
    }

    /* =====================================================
       MÉTHODES UTILITAIRES
       ===================================================== */

    private List<LinkedHashMap<String, Object>>
    lireResultatJson(
            Rapport rapport
    ) {

        verifierRapport(
                rapport
        );

        String resultatJson =
                rapport.getResultatDonnees();

        if (
                resultatJson == null
                        || resultatJson.isBlank()
        ) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucun résultat."
            );
        }

        try {

            TypeReference<
                    List<LinkedHashMap<String, Object>>
                    > typeReference =
                    new TypeReference<>() {
                    };

            return objectMapper.readValue(
                    resultatJson,
                    typeReference
            );

        } catch (JacksonException exception) {

            throw new IllegalStateException(
                    "Impossible de lire le résultat du rapport.",
                    exception
            );
        }
    }

    private void verifierRapport(
            Rapport rapport
    ) {

        if (
                rapport == null
        ) {
            throw new IllegalArgumentException(
                    "Le rapport est obligatoire."
            );
        }

        if (
                !"DISPONIBLE".equalsIgnoreCase(
                        rapport.getStatut()
                )
        ) {
            throw new IllegalStateException(
                    "Seul un rapport disponible peut être exporté."
            );
        }
    }

    private void verifierLignes(
            List<? extends Map<String, Object>> lignes
    ) {

        if (
                lignes == null
                        || lignes.isEmpty()
        ) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucune ligne à exporter."
            );
        }
    }

    private List<String> extraireColonnes(
            List<? extends Map<String, Object>> lignes
    ) {

        return new ArrayList<>(
                lignes
                        .get(0)
                        .keySet()
        );
    }

    private List<LinkedHashMap<String, Object>>
    convertirLignes(
            List<Map<String, Object>> lignes
    ) {

        verifierLignes(
                lignes
        );

        List<LinkedHashMap<String, Object>>
                lignesConverties =
                new ArrayList<>();

        for (
                Map<String, Object> ligne
                : lignes
        ) {

            lignesConverties.add(
                    new LinkedHashMap<>(
                            ligne
                    )
            );
        }

        return lignesConverties;
    }

    private void remplirCelluleExcel(
            Cell cellule,
            Object valeur
    ) {

        if (
                valeur == null
        ) {
            cellule.setCellValue("");
            return;
        }

        if (
                valeur instanceof Number nombre
        ) {
            cellule.setCellValue(
                    nombre.doubleValue()
            );

            return;
        }

        if (
                valeur instanceof Boolean booleen
        ) {
            cellule.setCellValue(
                    booleen
            );

            return;
        }

        cellule.setCellValue(
                Objects.toString(
                        valeur,
                        ""
                )
        );
    }

    private String echapperValeurCsv(
            String valeur
    ) {

        if (
                valeur == null
        ) {
            return "\"\"";
        }

        String valeurEchappee =
                valeur.replace(
                        "\"",
                        "\"\""
                );

        return "\""
                + valeurEchappee
                + "\"";
    }
}