package com.example.cdgreport.service;

import com.example.cdgreport.entity.Rapport;
import org.springframework.stereotype.Service;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/* Apache POI : export Excel */
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
/* PDF compatible avec java17*/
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

    public RapportExportService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Transforme le résultat JSON du rapport
     * en contenu CSV.
     */
    public byte[] exporterCsv(Rapport rapport) {

        List<LinkedHashMap<String, Object>> lignes =
                lireResultatJson(rapport);

        if (lignes.isEmpty()) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucune ligne à exporter."
            );
        }

        /*
         * Les clés de la première ligne correspondent
         * aux noms des colonnes.
         */
        List<String> colonnes =
                new ArrayList<>(lignes.get(0).keySet());

        StringBuilder csv = new StringBuilder();

        /*
         * Création de la première ligne :
         * les en-têtes du tableau.
         */
        String ligneEntete = colonnes.stream()
                .map(this::echapperValeurCsv)
                .collect(Collectors.joining(";"));

        csv.append(ligneEntete);
        csv.append(System.lineSeparator());

        /*
         * Création des lignes de données.
         */
        for (Map<String, Object> ligne : lignes) {

            String ligneCsv = colonnes.stream()
                    .map(colonne -> {

                        Object valeur =
                                ligne.get(colonne);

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

            csv.append(ligneCsv);
            csv.append(System.lineSeparator());
        }

        /*
         * Cette partie doit être placée
         * après la fin de la boucle for.
         *
         * Le BOM UTF-8 aide Excel à reconnaître
         * correctement les accents.
         */
        String contenuAvecBom =
                "\uFEFF" + csv;

        return contenuAvecBom.getBytes(
                StandardCharsets.UTF_8
        );
    }

    public byte[] exporterExcel(Rapport rapport) {

        List<LinkedHashMap<String, Object>> lignes =
                lireResultatJson(rapport);

        if (lignes.isEmpty()) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucune ligne à exporter."
            );
        }

        List<String> colonnes =
                new ArrayList<>(lignes.get(0).keySet());

        try (
                Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream =
                        new ByteArrayOutputStream()
        ) {
            Sheet feuille = workbook.createSheet("Rapport");

            /*
             * Style de la ligne d’en-tête.
             */
            Font policeEntete = workbook.createFont();
            policeEntete.setBold(true);

            CellStyle styleEntete =
                    workbook.createCellStyle();

            styleEntete.setFont(policeEntete);

            /*
             * Création de la première ligne :
             * noms des colonnes.
             */
            Row ligneEntete = feuille.createRow(0);

            for (int index = 0;
                 index < colonnes.size();
                 index++) {

                Cell cellule =
                        ligneEntete.createCell(index);

                cellule.setCellValue(
                        colonnes.get(index)
                );

                cellule.setCellStyle(styleEntete);
            }

            /*
             * Création des lignes de données.
             */
            for (int indexLigne = 0;
                 indexLigne < lignes.size();
                 indexLigne++) {

                Map<String, Object> ligne =
                        lignes.get(indexLigne);

                Row ligneExcel =
                        feuille.createRow(indexLigne + 1);

                for (int indexColonne = 0;
                     indexColonne < colonnes.size();
                     indexColonne++) {

                    String nomColonne =
                            colonnes.get(indexColonne);

                    Object valeur =
                            ligne.get(nomColonne);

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

            /*
             * Adaptation automatique de la largeur
             * de chaque colonne.
             */
            for (int index = 0;
                 index < colonnes.size();
                 index++) {

                feuille.autoSizeColumn(index);

                /*
                 * Limite la largeur pour éviter
                 * les colonnes excessivement grandes.
                 */
                int largeurActuelle =
                        feuille.getColumnWidth(index);

                int largeurMaximale =
                        50 * 256;

                if (largeurActuelle > largeurMaximale) {
                    feuille.setColumnWidth(
                            index,
                            largeurMaximale
                    );
                }
            }

            workbook.write(outputStream);

            return outputStream.toByteArray();

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Impossible de créer le fichier Excel.",
                    exception
            );
        }
    }

    //export PDF
    /**
     * Transforme le résultat du rapport en fichier PDF.
     */
    public byte[] exporterPdf(Rapport rapport) {

        List<LinkedHashMap<String, Object>> lignes =
                lireResultatJson(rapport);

        if (lignes.isEmpty()) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucune ligne à exporter."
            );
        }

        /*
         * Les clés de la première ligne deviennent
         * les colonnes du tableau PDF.
         */
        List<String> colonnes =
                new ArrayList<>(
                        lignes.get(0).keySet()
                );

        try (
                ByteArrayOutputStream outputStream =
                        new ByteArrayOutputStream()
        ) {
            /*
             * Création d’un document A4 en paysage.
             *
             * Les quatre nombres représentent :
             * marge gauche, droite, haut et bas.
             */
            Document document = new Document(
                    PageSize.A4.rotate(),
                    25,
                    25,
                    25,
                    25
            );

            /*
             * Association du document au flux mémoire.
             */
            PdfWriter.getInstance(
                    document,
                    outputStream
            );

            /*
             * Le document doit être ouvert avant
             * d’ajouter du contenu.
             */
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

            /*
             * Fermeture obligatoire du document
             * pour finaliser le fichier PDF.
             */
            document.close();

            return outputStream.toByteArray();

        } catch (
                DocumentException |
                IOException exception
        ) {
            throw new IllegalStateException(
                    "Impossible de créer le fichier PDF.",
                    exception
            );
        }
    }

    //methode privée de pdf
    /**
     * Ajoute le titre du rapport dans le PDF.
     */
    private void ajouterTitrePdf(
            Document document,
            Rapport rapport
    ) throws DocumentException {

        /*
         * On utilise le nom complet de Font OpenPDF
         * pour éviter le conflit avec Font d’Apache POI.
         */
        com.lowagie.text.Font policeTitre =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        18
                );

        String titre = rapport.getTitre();

        if (titre == null || titre.isBlank()) {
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

        paragrapheTitre.setSpacingAfter(16);

        document.add(paragrapheTitre);
    }
    /**
     * Ajoute quelques informations générales
     * sur le rapport dans le PDF.
     */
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
                .append(rapport.getIdRapport())
                .append("\n");

        texteInformations
                .append("Statut : ")
                .append(rapport.getStatut())
                .append("\n");

        texteInformations
                .append("Nombre de lignes : ")
                .append(nombreLignes);

        /*
         * Ajout facultatif de la date du résultat.
         */
        if (rapport.getDateResultat() != null) {

            texteInformations
                    .append("\n")
                    .append("Date du résultat : ")
                    .append(rapport.getDateResultat());
        }

        Paragraph informations =
                new Paragraph(
                        texteInformations.toString(),
                        policeInformations
                );

        informations.setSpacingAfter(15);

        document.add(informations);
    }

    /**
     * Ajoute le tableau de résultat dans le PDF.
     */
    private void ajouterTableauPdf(
            Document document,
            List<String> colonnes,
            List<LinkedHashMap<String, Object>> lignes
    ) throws DocumentException {

        if (colonnes == null || colonnes.isEmpty()) {
            throw new IllegalStateException(
                    "Le rapport ne contient aucune colonne."
            );
        }

        PdfPTable tableau =
                new PdfPTable(colonnes.size());

        /*
         * Le tableau occupe toute la largeur disponible.
         */
        tableau.setWidthPercentage(100);

        /*
         * La première ligne sera répétée comme en-tête
         * sur chaque nouvelle page.
         */
        tableau.setHeaderRows(1);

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

        /*
         * Création des cellules d’en-tête.
         */
        for (String colonne : colonnes) {

            String nomColonne =
                    Objects.toString(
                            colonne,
                            ""
                    );

            Phrase texteEntete =
                    new Phrase(
                            nomColonne,
                            policeEntete
                    );

            PdfPCell celluleEntete =
                    new PdfPCell(texteEntete);

            celluleEntete.setBackgroundColor(
                    new Color(
                            234,
                            243,
                            249
                    )
            );

            celluleEntete.setPadding(6);

            celluleEntete.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            celluleEntete.setVerticalAlignment(
                    Element.ALIGN_MIDDLE
            );

            tableau.addCell(celluleEntete);
        }

        /*
         * Création des cellules de données.
         */
        for (Map<String, Object> ligne : lignes) {

            for (String colonne : colonnes) {

                Object valeur =
                        ligne.get(colonne);

                String valeurTexte =
                        Objects.toString(
                                valeur,
                                ""
                        );

                Phrase texteCellule =
                        new Phrase(
                                valeurTexte,
                                policeDonnees
                        );

                PdfPCell cellule =
                        new PdfPCell(texteCellule);

                cellule.setPadding(5);

                cellule.setVerticalAlignment(
                        Element.ALIGN_MIDDLE
                );

                cellule.setHorizontalAlignment(
                        Element.ALIGN_LEFT
                );

                tableau.addCell(cellule);
            }
        }

        document.add(tableau);
    }

    private void remplirCelluleExcel(
            Cell cellule,
            Object valeur
    ) {
        if (valeur == null) {
            cellule.setCellValue("");
            return;
        }

        if (valeur instanceof Integer nombre) {
            cellule.setCellValue(
                    nombre.doubleValue()
            );
            return;
        }

        if (valeur instanceof Long nombre) {
            cellule.setCellValue(
                    nombre.doubleValue()
            );
            return;
        }

        if (valeur instanceof Double nombre) {
            cellule.setCellValue(nombre);
            return;
        }

        if (valeur instanceof Float nombre) {
            cellule.setCellValue(
                    nombre.doubleValue()
            );
            return;
        }

        if (valeur instanceof Boolean booleen) {
            cellule.setCellValue(booleen);
            return;
        }

        cellule.setCellValue(
                Objects.toString(valeur, "")
        );
    }

    /**
     * Transforme le JSON enregistré dans
     * resultatDonnees en liste de lignes Java.
     */
    private List<LinkedHashMap<String, Object>>
    lireResultatJson(Rapport rapport) {

        if (rapport == null) {
            throw new IllegalArgumentException(
                    "Le rapport est obligatoire."
            );
        }

        if (!"DISPONIBLE".equals(rapport.getStatut())) {
            throw new IllegalStateException(
                    "Seul un rapport disponible peut être exporté."
            );
        }

        String resultatJson =
                rapport.getResultatDonnees();

        if (resultatJson == null
                || resultatJson.isBlank()) {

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

    /**
     * Protège les caractères spéciaux du CSV.
     */
    private String echapperValeurCsv(String valeur) {

        if (valeur == null) {
            return "\"\"";
        }

        String valeurEchappee =
                valeur.replace(
                        "\"",
                        "\"\""
                );

        return "\"" + valeurEchappee + "\"";
    }
}