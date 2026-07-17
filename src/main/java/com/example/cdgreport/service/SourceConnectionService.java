package com.example.cdgreport.service;

import com.example.cdgreport.entity.SourceDonnees;
import com.example.cdgreport.repository.SourceDonneesRepository;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;

@Service
public class SourceConnectionService {

    /*
     * Repository utilisé pour lire les informations des sources
     * depuis la table SOURCE_DONNEES de la base principale pfaDB.
     */
    private final SourceDonneesRepository sourceDonneesRepository;

    /*
     * Environment permet de lire les propriétés définies dans
     * application.properties, notamment les mots de passe.
     */
    private final Environment environment;

    /*
     * Injection des dépendances par constructeur.
     * Spring fournit automatiquement le repository et Environment.
     */
    public SourceConnectionService(
            SourceDonneesRepository sourceDonneesRepository,
            Environment environment
    ) {
        this.sourceDonneesRepository = sourceDonneesRepository;
        this.environment = environment;
    }

    /**
     * Teste la connexion à une source externe à partir de son identifiant.
     *
     * Étapes :
     * 1. Chercher la source dans pfaDB.
     * 2. Construire l'URL JDBC.
     * 3. Récupérer le mot de passe depuis application.properties.
     * 4. Ouvrir la connexion.
     * 5. Vérifier que la connexion est valide.
     *
     * @param idSource identifiant de la source dans SOURCES_DONNEES
     * @return true si la connexion est valide
     */
    public boolean testerConnexion(Long idSource) {

        SourceDonnees source = chercherSourceParId(idSource);

        String urlJdbc = construireUrlJdbc(source);

        String motDePasse = recupererSecret(
                source.getReferenceSecret()
        );

        /*
         * Le try-with-resources ferme automatiquement la connexion
         * après le test, même en cas d'erreur.
         */
        try (Connection connection = DriverManager.getConnection(
                urlJdbc,
                source.getUsernameTechnique(),
                motDePasse
        )) {

            /*
             * Vérifie que la connexion répond dans un délai
             * maximum de 5 secondes.
             */
            return connection.isValid(5);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Échec de connexion à la source « "
                            + source.getNomSource()
                            + " » : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    /**
     * Teste la connexion à une source à partir de son nom.
     *
     * Cette méthode utilise :
     * findByNomSourceIgnoreCase(...)
     * défini dans SourceDonneesRepository.
     *
     * @param nomSource nom de la source
     * @return true si la connexion est valide
     */
    public boolean testerConnexionParNom(String nomSource) {

        SourceDonnees source = chercherSourceParNom(nomSource);

        String urlJdbc = construireUrlJdbc(source);

        String motDePasse = recupererSecret(
                source.getReferenceSecret()
        );

        try (Connection connection = DriverManager.getConnection(
                urlJdbc,
                source.getUsernameTechnique(),
                motDePasse
        )) {

            return connection.isValid(5);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Échec de connexion à la source « "
                            + source.getNomSource()
                            + " » : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    /**
     * Ouvre une connexion à une source externe.
     *
     * Cette méthode sera utilisée plus tard pour exécuter les
     * requêtes SQL des rapports.
     *
     * La méthode qui appelle ouvrirConnexion devra fermer la connexion.
     *
     * @param idSource identifiant de la source
     * @return une connexion JDBC ouverte
     */
    public Connection ouvrirConnexion(Long idSource) {

        SourceDonnees source = chercherSourceParId(idSource);

        String urlJdbc = construireUrlJdbc(source);

        String motDePasse = recupererSecret(
                source.getReferenceSecret()
        );

        try {
            return DriverManager.getConnection(
                    urlJdbc,
                    source.getUsernameTechnique(),
                    motDePasse
            );

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Impossible d'ouvrir la connexion à la source « "
                            + source.getNomSource()
                            + " » : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    /**
     * Cherche une source par son identifiant.
     */
    private SourceDonnees chercherSourceParId(Long idSource) {

        if (idSource == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de la source est obligatoire"
            );
        }

        return sourceDonneesRepository.findById(idSource)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Source de données introuvable avec l'identifiant : "
                                + idSource
                ));
    }

    /**
     * Cherche une source par son nom sans tenir compte
     * des majuscules et minuscules.
     */
    private SourceDonnees chercherSourceParNom(String nomSource) {

        if (nomSource == null || nomSource.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de la source est obligatoire"
            );
        }

        return sourceDonneesRepository
                .findByNomSourceIgnoreCase(nomSource.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Source de données introuvable avec le nom : "
                                + nomSource
                ));
    }

    /**
     * Construit l'URL JDBC selon le type du SGBD.
     *
     * @param source informations de connexion stockées dans la base
     * @return URL JDBC complète
     */
    private String construireUrlJdbc(SourceDonnees source) {

        verifierConfigurationSource(source);

        /*
         * Transformation en majuscules pour accepter :
         * MYSQL, mysql, MySql, etc.
         */
        String typeSgbd = source.getTypeSgbd()
                .trim()
                .toUpperCase(Locale.ROOT);

        return switch (typeSgbd) {

            /*
             * Exemple :
             * jdbc:sqlserver://localhost:1433;
             * databaseName=CDGReport_RH;
             * encrypt=true;
             * trustServerCertificate=true
             */
            case "SQL_SERVER", "SQLSERVER" ->
                    "jdbc:sqlserver://"
                            + source.getHost().trim()
                            + ":"
                            + source.getPort()
                            + ";databaseName="
                            + source.getNomBase().trim()
                            + ";encrypt=true"
                            + ";trustServerCertificate=true";

            /*
             * Exemple :
             * jdbc:oracle:thin:@//localhost:1521/FREEPDB1
             *
             * Pour Oracle, nomBase contient le nom du service,
             * par exemple FREEPDB1.
             */
            case "ORACLE" ->
                    "jdbc:oracle:thin:@//"
                            + source.getHost().trim()
                            + ":"
                            + source.getPort()
                            + "/"
                            + source.getNomBase().trim();

            /*
             * Exemple :
             * jdbc:mysql://localhost:3307/cdgreport_retraites
             */
            case "MYSQL" ->
                    "jdbc:mysql://"
                            + source.getHost().trim()
                            + ":"
                            + source.getPort()
                            + "/"
                            + source.getNomBase().trim();

            default -> throw new IllegalArgumentException(
                    "Type de SGBD non pris en charge : "
                            + source.getTypeSgbd()
            );
        };
    }

    /**
     * Récupère le vrai mot de passe depuis application.properties.
     *
     * Exemple :
     *
     * La table contient :
     * reference_secret = CDGREPORT_RH_PASSWORD
     *
     * Le service cherche alors :
     * sources.secrets.CDGREPORT_RH_PASSWORD
     */
    private String recupererSecret(String referenceSecret) {

        if (referenceSecret == null || referenceSecret.isBlank()) {
            throw new IllegalStateException(
                    "La référence du secret est absente"
            );
        }

        String nomPropriete =
                "sources.secrets." + referenceSecret.trim();

        String motDePasse =
                environment.getProperty(nomPropriete);

        if (motDePasse == null || motDePasse.isBlank()) {
            throw new IllegalStateException(
                    "Secret absent dans application.properties pour : "
                            + nomPropriete
            );
        }

        return motDePasse;
    }

    /**
     * Vérifie que la source contient toutes les informations
     * nécessaires pour construire une connexion JDBC.
     */
    private void verifierConfigurationSource(SourceDonnees source) {

        if (source == null) {
            throw new IllegalArgumentException(
                    "La source de données est obligatoire"
            );
        }

        if (source.getTypeSgbd() == null
                || source.getTypeSgbd().isBlank()) {
            throw new IllegalArgumentException(
                    "Le type du SGBD est obligatoire"
            );
        }

        if (source.getHost() == null
                || source.getHost().isBlank()) {
            throw new IllegalArgumentException(
                    "L'adresse du serveur est obligatoire"
            );
        }

        if (source.getPort() == null) {
            throw new IllegalArgumentException(
                    "Le port de la source est obligatoire"
            );
        }

        if (source.getPort() <= 0
                || source.getPort() > 65535) {
            throw new IllegalArgumentException(
                    "Le port de la source est invalide : "
                            + source.getPort()
            );
        }

        if (source.getNomBase() == null
                || source.getNomBase().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de la base ou du service est obligatoire"
            );
        }

        if (source.getUsernameTechnique() == null
                || source.getUsernameTechnique().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de l'utilisateur technique est obligatoire"
            );
        }

        if (source.getReferenceSecret() == null
                || source.getReferenceSecret().isBlank()) {
            throw new IllegalArgumentException(
                    "La référence du secret est obligatoire"
            );
        }
    }
}