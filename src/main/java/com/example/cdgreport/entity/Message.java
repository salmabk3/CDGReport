package com.example.cdgreport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "MESSAGE",
        schema = "dbo"
)
public class Message {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    @Column(name = "id_message")
    private Long idMessage;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_conversation",
            nullable = false
    )
    private Conversation conversation;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_expediteur",
            nullable = false
    )
    private AppUser expediteur;

    @Column(
            name = "type_message",
            nullable = false,
            length = 20
    )
    private String typeMessage;

    @Column(
            name = "contenu",
            columnDefinition = "NVARCHAR(MAX)"
    )
    private String contenu;

    /**
     * Rapport facultatif partagé
     * dans la conversation.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rapport")
    private Rapport rapport;

    @Column(
            name = "format_export",
            length = 20
    )
    private String formatExport;

    @Column(
            name = "date_envoi",
            nullable = false
    )
    private LocalDateTime dateEnvoi;

    @Column(
            name = "modifie",
            nullable = false
    )
    private boolean modifie;

    @Column(
            name = "supprime",
            nullable = false
    )
    private boolean supprime;

    @PrePersist
    public void avantInsertion() {

        if (typeMessage == null
                || typeMessage.isBlank()) {
            typeMessage = "TEXTE";
        }

        if (dateEnvoi == null) {
            dateEnvoi = LocalDateTime.now();
        }

        modifie = false;
        supprime = false;
    }

    public Long getIdMessage() {
        return idMessage;
    }

    public void setIdMessage(Long idMessage) {
        this.idMessage = idMessage;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(
            Conversation conversation
    ) {
        this.conversation = conversation;
    }

    public AppUser getExpediteur() {
        return expediteur;
    }

    public void setExpediteur(
            AppUser expediteur
    ) {
        this.expediteur = expediteur;
    }

    public String getTypeMessage() {
        return typeMessage;
    }

    public void setTypeMessage(
            String typeMessage
    ) {
        this.typeMessage = typeMessage;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Rapport getRapport() {
        return rapport;
    }

    public void setRapport(Rapport rapport) {
        this.rapport = rapport;
    }

    public String getFormatExport() {
        return formatExport;
    }

    public void setFormatExport(
            String formatExport
    ) {
        this.formatExport = formatExport;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(
            LocalDateTime dateEnvoi
    ) {
        this.dateEnvoi = dateEnvoi;
    }

    public boolean isModifie() {
        return modifie;
    }

    public void setModifie(boolean modifie) {
        this.modifie = modifie;
    }

    public boolean isSupprime() {
        return supprime;
    }

    public void setSupprime(boolean supprime) {
        this.supprime = supprime;
    }
}