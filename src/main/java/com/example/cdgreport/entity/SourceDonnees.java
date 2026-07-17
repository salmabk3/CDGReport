package com.example.cdgreport.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "SOURCES_DONNEES", schema = "dbo")
public class SourceDonnees {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_source")
    private Long idSource;

    @Column(name = "nom_source", nullable = false, unique = true)
    private String nomSource;

    @Column(name = "type_sgbd", nullable = false)
    private String typeSgbd;

    @Column(name = "host", nullable = false)
    private String host;

    @Column(name = "port", nullable = false)
    private Integer port;

    @Column(name = "nom_base", nullable = false)
    private String nomBase;

    @Column(name = "username_technique", nullable = false)
    private String usernameTechnique;

    @Column(name = "reference_secret", nullable = false)
    private String referenceSecret;

    @Column(name = "schema_source")
    private String schemaSource;

    public Long getIdSource() {
        return idSource;
    }

    public void setIdSource(Long idSource) {
        this.idSource = idSource;
    }

    public String getNomSource() {
        return nomSource;
    }

    public void setNomSource(String nomSource) {
        this.nomSource = nomSource;
    }

    public String getTypeSgbd() {
        return typeSgbd;
    }

    public void setTypeSgbd(String typeSgbd) {
        this.typeSgbd = typeSgbd;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getNomBase() {
        return nomBase;
    }

    public void setNomBase(String nomBase) {
        this.nomBase = nomBase;
    }

    public String getUsernameTechnique() {
        return usernameTechnique;
    }

    public void setUsernameTechnique(String usernameTechnique) {
        this.usernameTechnique = usernameTechnique;
    }

    public String getReferenceSecret() {
        return referenceSecret;
    }

    public void setReferenceSecret(String referenceSecret) {
        this.referenceSecret = referenceSecret;
    }

    public String getSchemaSource() {
        return schemaSource;
    }

    public void setSchemaSource(String schemaSource) {
        this.schemaSource = schemaSource;
    }
}