package com.example.cdgreport.dto;

import java.time.LocalDateTime;

public class MessageWebSocketEvent {

    private Long idConversation;
    private Long idMessage;

    private String typeEvenement;
    private String typeMessage;

    private String contenu;
    private String usernameExpediteur;
    private String nomExpediteur;

    private LocalDateTime dateEnvoi;

    private Long idRapport;
    private String titreRapport;
    private String formatExport;

    private long nombreTotalNonLus;
    private long nombreNonLusConversation;

    public MessageWebSocketEvent() {
    }

    public Long getIdConversation() {
        return idConversation;
    }

    public void setIdConversation(
            Long idConversation
    ) {
        this.idConversation = idConversation;
    }

    public Long getIdMessage() {
        return idMessage;
    }

    public void setIdMessage(
            Long idMessage
    ) {
        this.idMessage = idMessage;
    }

    public String getTypeEvenement() {
        return typeEvenement;
    }

    public void setTypeEvenement(
            String typeEvenement
    ) {
        this.typeEvenement = typeEvenement;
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

    public void setContenu(
            String contenu
    ) {
        this.contenu = contenu;
    }

    public String getUsernameExpediteur() {
        return usernameExpediteur;
    }

    public void setUsernameExpediteur(
            String usernameExpediteur
    ) {
        this.usernameExpediteur =
                usernameExpediteur;
    }

    public String getNomExpediteur() {
        return nomExpediteur;
    }

    public void setNomExpediteur(
            String nomExpediteur
    ) {
        this.nomExpediteur = nomExpediteur;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(
            LocalDateTime dateEnvoi
    ) {
        this.dateEnvoi = dateEnvoi;
    }

    public Long getIdRapport() {
        return idRapport;
    }

    public void setIdRapport(
            Long idRapport
    ) {
        this.idRapport = idRapport;
    }

    public String getTitreRapport() {
        return titreRapport;
    }

    public void setTitreRapport(
            String titreRapport
    ) {
        this.titreRapport = titreRapport;
    }

    public String getFormatExport() {
        return formatExport;
    }

    public void setFormatExport(
            String formatExport
    ) {
        this.formatExport = formatExport;
    }

    public long getNombreTotalNonLus() {
        return nombreTotalNonLus;
    }

    public void setNombreTotalNonLus(
            long nombreTotalNonLus
    ) {
        this.nombreTotalNonLus =
                nombreTotalNonLus;
    }

    public long getNombreNonLusConversation() {
        return nombreNonLusConversation;
    }

    public void setNombreNonLusConversation(
            long nombreNonLusConversation
    ) {
        this.nombreNonLusConversation =
                nombreNonLusConversation;
    }
}