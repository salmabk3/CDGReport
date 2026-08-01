package com.example.cdgreport.dto;

import java.time.LocalDateTime;

public class ConversationResume {

    private final Long idConversation;

    private final String nomContact;
    private final String prenomContact;
    private final String usernameContact;

    private final String dernierMessage;

    private final boolean dernierMessagePersonnel;

    private final LocalDateTime dateDerniereActivite;

    private final long nombreMessagesNonLus;

    public ConversationResume(
            Long idConversation,
            String nomContact,
            String prenomContact,
            String usernameContact,
            String dernierMessage,
            boolean dernierMessagePersonnel,
            LocalDateTime dateDerniereActivite,
            long nombreMessagesNonLus
    ) {
        this.idConversation = idConversation;
        this.nomContact = nomContact;
        this.prenomContact = prenomContact;
        this.usernameContact = usernameContact;
        this.dernierMessage = dernierMessage;
        this.dernierMessagePersonnel = dernierMessagePersonnel;
        this.dateDerniereActivite = dateDerniereActivite;
        this.nombreMessagesNonLus = nombreMessagesNonLus;
    }

    public Long getIdConversation() {
        return idConversation;
    }

    public String getNomContact() {
        return nomContact;
    }

    public String getPrenomContact() {
        return prenomContact;
    }

    public String getUsernameContact() {
        return usernameContact;
    }

    public String getDernierMessage() {
        return dernierMessage;
    }

    public boolean isDernierMessagePersonnel() {
        return dernierMessagePersonnel;
    }

    public LocalDateTime getDateDerniereActivite() {
        return dateDerniereActivite;
    }

    public String getNomCompletContact() {

        String prenom =
                prenomContact == null
                        ? ""
                        : prenomContact.trim();

        String nom =
                nomContact == null
                        ? ""
                        : nomContact.trim();

        return (prenom + " " + nom).trim();
    }

    public String getInitialesContact() {

        String initialePrenom =
                prenomContact != null
                        && !prenomContact.isBlank()
                        ? prenomContact.substring(0, 1)
                        : "";

        String initialeNom =
                nomContact != null
                        && !nomContact.isBlank()
                        ? nomContact.substring(0, 1)
                        : "";

        return (
                initialePrenom
                        + initialeNom
        ).toUpperCase();
    }

    public long getNombreMessagesNonLus() {
        return nombreMessagesNonLus;
    }
}