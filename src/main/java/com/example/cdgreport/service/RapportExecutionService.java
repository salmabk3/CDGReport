package com.example.cdgreport.service;
import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.service.MenuService;
import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.entity.SourceDonnees;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.RapportRepository;
import com.example.cdgreport.repository.SourceDonneesRepository;
import org.springframework.core.env.Environment;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class RapportExecutionService {

    private static final int NOMBRE_MAXIMUM_LIGNES = 1000;
    private static final int DELAI_MAXIMUM_SECONDES = 30;

    private final RapportRepository rapportRepository;
    private final AppUserRepository appUserRepository;
    private final SourceDonneesRepository sourceDonneesRepository;
    private final ObjectMapper objectMapper;
    private final Environment environment;
    private final MenuService menuService;

    public RapportExecutionService(
            RapportRepository rapportRepository,
            AppUserRepository appUserRepository,
            SourceDonneesRepository sourceDonneesRepository,
            MenuService menuService,
            ObjectMapper objectMapper,
            Environment environment
    ) {
        this.rapportRepository = rapportRepository;
        this.appUserRepository = appUserRepository;
        this.sourceDonneesRepository =
                sourceDonneesRepository;
        this.menuService = menuService;
        this.objectMapper = objectMapper;
        this.environment = environment;
    }

    /**
     * Exécute la requête enregistrée dans un rapport.
     */
    @Transactional
    public Rapport executerRapport(
            Long idRapport,
            String usernameDsi
    ) {
        Rapport rapport = rapportRepository
                .findDetailByIdRapport(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Demande de rapport introuvable."
                        )
                );

        verifierRapportExecutable(
                rapport,
                usernameDsi
        );

        String requeteSql =
                rapport.getRequeteSql().trim();

        verifierRequeteLectureSeule(
                requeteSql
        );

        SourceDonnees source =
                rapport.getSourceDonnees();

        String motDePasse =
                obtenirMotDePasse(source);

        String urlJdbc =
                construireUrlJdbc(source);

        List<Map<String, Object>> lignes =
                executerSelect(
                        urlJdbc,
                        source.getUsernameTechnique(),
                        motDePasse,
                        requeteSql
                );

        String resultatJson;

        try {
            resultatJson =
                    objectMapper.writeValueAsString(
                            lignes
                    );

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Impossible de convertir le résultat en JSON.",
                    exception
            );
        }

        rapport.setResultatDonnees(
                resultatJson
        );

        rapport.setDateResultat(
                LocalDateTime.now()
        );

        rapport.setStatut(
                "DISPONIBLE"
        );

        return rapportRepository
                .saveAndFlush(rapport);
    }

    /**
     * Teste la connexion à une source
     * sans exécuter de requête SQL.
     */
    @Transactional(readOnly = true)
    public String testerConnexion(
            Long idSource
    ) {
        if (idSource == null) {
            throw new IllegalArgumentException(
                    "Veuillez sélectionner une source de données."
            );
        }

        SourceDonnees source =
                sourceDonneesRepository
                        .findById(idSource)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Source de données introuvable."
                                )
                        );

        String urlJdbc =
                construireUrlJdbc(source);

        String motDePasse =
                obtenirMotDePasse(source);

        try (
                Connection connexion =
                        DriverManager.getConnection(
                                urlJdbc,
                                source.getUsernameTechnique(),
                                motDePasse
                        )
        ) {
            boolean connexionValide =
                    connexion.isValid(5);

            if (!connexionValide) {
                throw new IllegalStateException(
                        "La connexion à la source n'est pas valide."
                );
            }

            return "Connexion réussie avec la source « "
                    + source.getNomSource()
                    + " ».";

        } catch (SQLException exception) {

            throw new IllegalStateException(
                    "Échec de la connexion à la source « "
                            + source.getNomSource()
                            + " » : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    /**
     * Vérifie que le rapport peut être exécuté
     * par la DSI connectée.
     */
    private void verifierRapportExecutable(
            Rapport rapport,
            String usernameDsi
    ) {
        if (!"EN_COURS".equalsIgnoreCase(
                rapport.getStatut()
        )) {
            throw new IllegalStateException(
                    "Seul un rapport en cours peut être exécuté."
            );
        }

        if (rapport.getSourceDonnees() == null) {
            throw new IllegalStateException(
                    "Aucune source de données n'a été sélectionnée."
            );
        }

        if (rapport.getRequeteSql() == null
                || rapport.getRequeteSql().isBlank()) {

            throw new IllegalStateException(
                    "Aucune requête SQL n'a été enregistrée."
            );
        }

        AppUser dsi =
                trouverUtilisateurParUsername(
                        usernameDsi
                );

        if (!"DSI".equalsIgnoreCase(
                dsi.getTypeUtilisateur()
        )) {
            throw new AccessDeniedException(
                    "Seul un utilisateur DSI peut exécuter un rapport."
            );
        }

        if (rapport.getTraitant() == null) {
            throw new AccessDeniedException(
                    "Cette demande n'a aucun traitant."
            );
        }

        if (!rapport.getTraitant()
                .getIdUtilisateur()
                .equals(dsi.getIdUtilisateur())) {

            throw new AccessDeniedException(
                    "Cette demande est prise en charge "
                            + "par un autre utilisateur DSI."
            );
        }
    }

    /**
     * Autorise uniquement une requête SELECT.
     */
    private void verifierRequeteLectureSeule(
            String requeteSql
    ) {
        if (requeteSql == null
                || requeteSql.isBlank()) {

            throw new IllegalArgumentException(
                    "La requête SQL est obligatoire."
            );
        }

        String requeteNormalisee =
                requeteSql
                        .trim()
                        .toUpperCase(Locale.ROOT);

        if (!requeteNormalisee.startsWith(
                "SELECT"
        )) {
            throw new IllegalArgumentException(
                    "Seules les requêtes SELECT sont autorisées."
            );
        }

        String[] instructionsInterdites = {
                "INSERT",
                "UPDATE",
                "DELETE",
                "DROP",
                "ALTER",
                "TRUNCATE",
                "CREATE",
                "MERGE",
                "EXEC",
                "EXECUTE",
                "GRANT",
                "REVOKE"
        };

        for (String instruction :
                instructionsInterdites) {

            if (requeteNormalisee.matches(
                    "(?s).*\\b"
                            + instruction
                            + "\\b.*"
            )) {
                throw new IllegalArgumentException(
                        "Instruction SQL interdite : "
                                + instruction
                );
            }
        }

        String sansPointVirguleFinal =
                requeteNormalisee.replaceFirst(
                        ";\\s*$",
                        ""
                );

        if (sansPointVirguleFinal.contains(
                ";"
        )) {
            throw new IllegalArgumentException(
                    "Une seule instruction SQL est autorisée."
            );
        }
    }

    /**
     * Construit l'URL JDBC selon le SGBD.
     */
    private String construireUrlJdbc(
            SourceDonnees source
    ) {
        String typeSgbd =
                source.getTypeSgbd()
                        .trim()
                        .toUpperCase(Locale.ROOT)
                        .replace("-", "_")
                        .replace(" ", "_");

        return switch (typeSgbd) {

            case "SQL_SERVER", "SQLSERVER" ->
                    "jdbc:sqlserver://"
                            + source.getHost()
                            + ":"
                            + source.getPort()
                            + ";databaseName="
                            + source.getNomBase()
                            + ";encrypt=true"
                            + ";trustServerCertificate=true";

            case "MYSQL" ->
                    "jdbc:mysql://"
                            + source.getHost()
                            + ":"
                            + source.getPort()
                            + "/"
                            + source.getNomBase()
                            + "?useSSL=false"
                            + "&allowPublicKeyRetrieval=true"
                            + "&serverTimezone=UTC";

            case "ORACLE" ->
                    "jdbc:oracle:thin:@//"
                            + source.getHost()
                            + ":"
                            + source.getPort()
                            + "/"
                            + source.getNomBase();

            default ->
                    throw new IllegalArgumentException(
                            "Type de SGBD non supporté : "
                                    + source.getTypeSgbd()
                    );
        };
    }

    /**
     * Récupère le mot de passe à partir
     * de referenceSecret.
     */
    private String obtenirMotDePasse(
            SourceDonnees source
    ) {
        String referenceSecret =
                source.getReferenceSecret();

        if (referenceSecret == null
                || referenceSecret.isBlank()) {

            throw new IllegalStateException(
                    "La référence du secret est absente "
                            + "pour la source "
                            + source.getNomSource()
                            + "."
            );
        }

        String motDePasse =
                environment.getProperty(
                        referenceSecret.trim()
                );

        if (motDePasse == null
                || motDePasse.isBlank()) {

            throw new IllegalStateException(
                    "Le secret « "
                            + referenceSecret
                            + " » est introuvable dans la configuration."
            );
        }

        return motDePasse;
    }

    /**
     * Ouvre une connexion JDBC et exécute le SELECT.
     */
    private List<Map<String, Object>> executerSelect(
            String urlJdbc,
            String username,
            String motDePasse,
            String requeteSql
    ) {
        List<Map<String, Object>> lignes =
                new ArrayList<>();

        try (
                Connection connexion =
                        DriverManager.getConnection(
                                urlJdbc,
                                username,
                                motDePasse
                        );

                Statement statement =
                        connexion.createStatement()
        ) {
            connexion.setReadOnly(true);

            statement.setMaxRows(
                    NOMBRE_MAXIMUM_LIGNES
            );

            statement.setQueryTimeout(
                    DELAI_MAXIMUM_SECONDES
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery(
                                    requeteSql
                            )
            ) {
                ResultSetMetaData metadata =
                        resultSet.getMetaData();

                int nombreColonnes =
                        metadata.getColumnCount();

                while (resultSet.next()) {

                    Map<String, Object> ligne =
                            new LinkedHashMap<>();

                    for (
                            int index = 1;
                            index <= nombreColonnes;
                            index++
                    ) {
                        String nomColonne =
                                metadata.getColumnLabel(
                                        index
                                );

                        Object valeur =
                                resultSet.getObject(
                                        index
                                );

                        ligne.put(
                                nomColonne,
                                valeur
                        );
                    }

                    lignes.add(ligne);
                }
            }

            return lignes;

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Erreur pendant l'exécution de la requête : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    private AppUser trouverUtilisateurParUsername(
            String usernameAd
    ) {
        String usernameNormalise =
                normaliserUsername(
                        usernameAd
                );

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

    private String normaliserUsername(
            String usernameAd
    ) {
        if (usernameAd == null
                || usernameAd.isBlank()) {

            throw new IllegalArgumentException(
                    "Le nom d'utilisateur est obligatoire."
            );
        }

        String username =
                usernameAd.trim();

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

    @Transactional
    public Rapport executerEtClasserRapport(
            Long idRapport,
            Long idSource,
            String requeteSql,
            String modeMenu,
            Long idMenu,
            String nouveauLibelleMenu,
            String libelleSousMenu,
            String usernameDsi
    ) {
        Rapport rapport = rapportRepository
                .findDetailByIdRapport(idRapport)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Demande de rapport introuvable."
                        )
                );

        verifierRapportExecutable(
                rapport,
                usernameDsi
        );

        if (idSource == null) {
            throw new IllegalArgumentException(
                    "La source de données est obligatoire."
            );
        }

        if (requeteSql == null
                || requeteSql.isBlank()) {
            throw new IllegalArgumentException(
                    "La requête SQL est obligatoire."
            );
        }

        if (modeMenu == null
                || modeMenu.isBlank()) {
            throw new IllegalArgumentException(
                    "Le mode de classement du menu est obligatoire."
            );
        }

        if (libelleSousMenu == null
                || libelleSousMenu.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du sous-menu DSI est obligatoire."
            );
        }

        SourceDonnees source =
                sourceDonneesRepository
                        .findById(idSource)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Source de données introuvable."
                                )
                        );

        verifierRequeteLectureSeule(
                requeteSql
        );

        String motDePasse =
                obtenirMotDePasse(source);

        String urlJdbc =
                construireUrlJdbc(source);

        List<Map<String, Object>> lignes =
                executerSelect(
                        urlJdbc,
                        source.getUsernameTechnique(),
                        motDePasse,
                        requeteSql.trim()
                );

        String resultatJson;

        try {
            resultatJson =
                    objectMapper.writeValueAsString(
                            lignes
                    );

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Impossible de convertir le résultat en JSON.",
                    exception
            );
        }

        /*
         * Les informations du rapport ne sont modifiées
         * qu'après la réussite de l'exécution SQL.
         */
        rapport.setSourceDonnees(source);
        rapport.setRequeteSql(requeteSql.trim());
        rapport.setResultatDonnees(resultatJson);
        rapport.setDateResultat(LocalDateTime.now());
        rapport.setStatut("DISPONIBLE");

        Menu menuDsi =
                menuService.trouverOuCreerMenu(
                        usernameDsi,
                        modeMenu,
                        idMenu,
                        nouveauLibelleMenu
                );

        menuService.creerSousMenu(
                usernameDsi,
                menuDsi,
                libelleSousMenu,
                rapport
        );

        return rapportRepository.saveAndFlush(
                rapport
        );
    }

}