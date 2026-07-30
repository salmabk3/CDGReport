package com.example.cdgreport.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clé primaire composée de la table
 * PARTICIPANT_CONVERSATION.
 */
public class ParticipantConversationId implements Serializable{
    private Long conversation;
    private Long utilisateur;

    public ParticipantConversationId() {
    }

    public ParticipantConversationId(Long conversation, Long utilisateur) {
        this.conversation = conversation;
        this.utilisateur = utilisateur;
    }

    public Long getConversation() {
        return conversation;
    }
    public void setConversation(Long conversation) {
        this.conversation = conversation;
    }
    public Long getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Long utilisateur) {
        this.utilisateur = utilisateur;
    }


    //vérifier si deux clés composées représentent la même ligne
    @Override
    public boolean equals(Object objet) {
        if (this==objet){return true;}
        if (objet==null||getClass()!=objet.getClass()){return false;}

        ParticipantConversationId autre=(ParticipantConversationId) objet;
        return Objects.equals(conversation, autre.conversation) && Objects.equals(utilisateur, autre.utilisateur);
    }

    //hashCode() produit un nombre calculé, HashSet et HashMap, utilisent ce nombre pour retrouver et comparer les objets
    //Si deux objets sont égaux avec equals(),
    //ils doivent produire le même hashCode().
    @Override
    public int hashCode() {
        return Objects.hash(conversation, utilisateur);
    }
}
