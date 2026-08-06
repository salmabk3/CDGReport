package com.example.cdgreport.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "FILTRE_RAPPORT",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UQ_FILTRE_RAPPORT_PARAMETRE",
                        columnNames = {
                                "id_rapport",
                                "nom_parametre"
                        }
                )
        }
)
public class FiltreRapport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_filtre")
    private Long idFiltre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_rapport",
            nullable = false
    )
    private Rapport rapport;

    @Column(
            name = "nom_parametre",
            nullable = false,
            length = 100
    )
    private String nomParametre;

    @Column(
            name = "libelle_filtre",
            nullable = false,
            length = 150
    )
    private String libelleFiltre;

    @Column(
            name = "type_filtre",
            nullable = false,
            length = 30
    )
    private String typeFiltre;

    @Column(
            name = "obligatoire",
            nullable = false
    )
    private boolean obligatoire = false;

    @Column(
            name = "ordre_affichage",
            nullable = false
    )
    private Integer ordreAffichage = 1;

    @Column(
            name = "valeur_par_defaut",
            length = 255
    )
    private String valeurParDefaut;

    @Column(
            name = "valeurs_possibles",
            columnDefinition = "NVARCHAR(MAX)"
    )
    private String valeursPossibles;

    @Column(
            name = "actif",
            nullable = false
    )
    private boolean actif = true;

    public FiltreRapport() {
    }

    public Long getIdFiltre() {
        return idFiltre;
    }

    public void setIdFiltre(Long idFiltre) {
        this.idFiltre = idFiltre;
    }

    public Rapport getRapport() {
        return rapport;
    }

    public void setRapport(Rapport rapport) {
        this.rapport = rapport;
    }

    public String getNomParametre() {
        return nomParametre;
    }

    public void setNomParametre(String nomParametre) {
        this.nomParametre = nomParametre;
    }

    public String getLibelleFiltre() {
        return libelleFiltre;
    }

    public void setLibelleFiltre(String libelleFiltre) {
        this.libelleFiltre = libelleFiltre;
    }

    public String getTypeFiltre() {
        return typeFiltre;
    }

    public void setTypeFiltre(String typeFiltre) {
        this.typeFiltre = typeFiltre;
    }

    public boolean isObligatoire() {
        return obligatoire;
    }

    public void setObligatoire(boolean obligatoire) {
        this.obligatoire = obligatoire;
    }

    public Integer getOrdreAffichage() {
        return ordreAffichage;
    }

    public void setOrdreAffichage(Integer ordreAffichage) {
        this.ordreAffichage = ordreAffichage;
    }

    public String getValeurParDefaut() {
        return valeurParDefaut;
    }

    public void setValeurParDefaut(String valeurParDefaut) {
        this.valeurParDefaut = valeurParDefaut;
    }

    public String getValeursPossibles() {
        return valeursPossibles;
    }

    public void setValeursPossibles(String valeursPossibles) {
        this.valeursPossibles = valeursPossibles;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}