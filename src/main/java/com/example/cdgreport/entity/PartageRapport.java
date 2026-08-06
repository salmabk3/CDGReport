package com.example.cdgreport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "PARTAGE_RAPPORT",
        schema = "dbo",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UQ_PARTAGE_RAPPORT",
                        columnNames = {
                                "id_rapport",
                                "id_destinataire"
                        }
                )
        }
)
public class PartageRapport {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    @Column(name = "id_partage")
    private Long idPartage;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_rapport",
            nullable = false
    )
    private Rapport rapport;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_destinataire",
            nullable = false
    )
    private AppUser destinataire;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_partageur",
            nullable = false
    )
    private AppUser partageur;

    @Column(
            name = "autorisation_consultation",
            nullable = false
    )
    private boolean autorisationConsultation;

    @Column(
            name = "autorisation_export",
            nullable = false
    )
    private boolean autorisationExport;

    @Column(
            name = "actif",
            nullable = false
    )
    private boolean actif;

    @Column(
            name = "date_partage",
            nullable = false
    )
    private LocalDateTime datePartage;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;

    @Column(
            name = "message_partage",
            length = 500
    )
    private String messagePartage;

    @PrePersist
    public void avantInsertion() {

        if (datePartage == null) {
            datePartage = LocalDateTime.now();
        }
    }

    public Long getIdPartage() {
        return idPartage;
    }

    public void setIdPartage(
            Long idPartage
    ) {
        this.idPartage = idPartage;
    }

    public Rapport getRapport() {
        return rapport;
    }

    public void setRapport(
            Rapport rapport
    ) {
        this.rapport = rapport;
    }

    public AppUser getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(
            AppUser destinataire
    ) {
        this.destinataire = destinataire;
    }

    public AppUser getPartageur() {
        return partageur;
    }

    public void setPartageur(
            AppUser partageur
    ) {
        this.partageur = partageur;
    }

    public boolean isAutorisationConsultation() {
        return autorisationConsultation;
    }

    public void setAutorisationConsultation(
            boolean autorisationConsultation
    ) {
        this.autorisationConsultation =
                autorisationConsultation;
    }

    public boolean isAutorisationExport() {
        return autorisationExport;
    }

    public void setAutorisationExport(
            boolean autorisationExport
    ) {
        this.autorisationExport =
                autorisationExport;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(
            boolean actif
    ) {
        this.actif = actif;
    }

    public LocalDateTime getDatePartage() {
        return datePartage;
    }

    public void setDatePartage(
            LocalDateTime datePartage
    ) {
        this.datePartage = datePartage;
    }

    public LocalDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(
            LocalDateTime dateExpiration
    ) {
        this.dateExpiration = dateExpiration;
    }

    public String getMessagePartage() {
        return messagePartage;
    }

    public void setMessagePartage(
            String messagePartage
    ) {
        this.messagePartage = messagePartage;
    }
}