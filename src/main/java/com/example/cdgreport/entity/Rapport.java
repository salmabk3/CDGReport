package com.example.cdgreport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "RAPPORT", schema = "dbo")
public class Rapport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rapport")
    private Long idRapport;

    @Column(
            name = "titre",
            nullable = false,
            length = 200
    )
    private String titre;

    @Column(
            name = "description_besoin",
            nullable = false
    )
    private String descriptionBesoin;

    @Column(
            name = "statut",
            nullable = false,
            length = 30
    )
    private String statut;

    @Column(name = "requete_sql")
    private String requeteSql;

    @Column(name = "resultat_donnees")
    private String resultatDonnees;

    @Column(name = "date_resultat")
    private LocalDateTime dateResultat;

    @Column(
            name = "date_demande",
            nullable = false
    )
    private LocalDateTime dateDemande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_demandeur",
            nullable = false
    )
    private AppUser demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_traitant")
    private AppUser traitant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_source")
    private SourceDonnees sourceDonnees;

    @OneToMany(mappedBy = "rapport")
    private List<SousMenu> sousMenus =
            new ArrayList<>();

    /**
     * Valeurs automatiquement définies
     * avant l'insertion en base.
     */
    @PrePersist
    public void avantInsertion() {

        if (dateDemande == null) {
            dateDemande = LocalDateTime.now();
        }

        /*
         * La contrainte SQL autorise :
         * SOUMIS, EN_COURS, DISPONIBLE et REJETE.
         */
        if (statut == null || statut.isBlank()) {
            statut = "SOUMIS";
        }
    }

    public Long getIdRapport() {
        return idRapport;
    }

    public void setIdRapport(Long idRapport) {
        this.idRapport = idRapport;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescriptionBesoin() {
        return descriptionBesoin;
    }

    public void setDescriptionBesoin(
            String descriptionBesoin
    ) {
        this.descriptionBesoin = descriptionBesoin;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getRequeteSql() {
        return requeteSql;
    }

    public void setRequeteSql(String requeteSql) {
        this.requeteSql = requeteSql;
    }

    public String getResultatDonnees() {
        return resultatDonnees;
    }

    public void setResultatDonnees(
            String resultatDonnees
    ) {
        this.resultatDonnees = resultatDonnees;
    }

    public LocalDateTime getDateResultat() {
        return dateResultat;
    }

    public void setDateResultat(
            LocalDateTime dateResultat
    ) {
        this.dateResultat = dateResultat;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(
            LocalDateTime dateDemande
    ) {
        this.dateDemande = dateDemande;
    }

    public AppUser getDemandeur() {
        return demandeur;
    }

    public void setDemandeur(AppUser demandeur) {
        this.demandeur = demandeur;
    }

    public AppUser getTraitant() {
        return traitant;
    }

    public void setTraitant(AppUser traitant) {
        this.traitant = traitant;
    }

    public SourceDonnees getSourceDonnees() {
        return sourceDonnees;
    }

    public void setSourceDonnees(
            SourceDonnees sourceDonnees
    ) {
        this.sourceDonnees = sourceDonnees;
    }

    public List<SousMenu> getSousMenus() {
        return sousMenus;
    }

    public void setSousMenus(
            List<SousMenu> sousMenus
    ) {
        this.sousMenus = sousMenus;
    }
}