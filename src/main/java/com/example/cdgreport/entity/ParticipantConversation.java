package com.example.cdgreport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "PARTICIPANT_CONVERSATION",
        schema = "dbo"
)

//clé primaire de cette entité est composée de conversation/utilisateur
@IdClass(ParticipantConversationId.class)
public class ParticipantConversation {

    @Id
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_conversation",
            nullable = false
    )
    private Conversation conversation;

    @Id
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_utilisateur",
            nullable = false
    )
    private AppUser utilisateur;

    @Column(
            name = "date_ajout",
            nullable = false
    )
    private LocalDateTime dateAjout;

    @Column(
            name = "actif",
            nullable = false
    )
    private boolean actif;

    @Column(name = "date_derniere_lecture")
    private LocalDateTime dateDerniereLecture;

    @PrePersist
    public void avantInsertion() {

        if (dateAjout == null) {
            dateAjout = LocalDateTime.now();
        }

        /*
         * À la création, le participant
         * appartient normalement à la conversation.
         */
        actif = true;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(
            Conversation conversation
    ) {
        this.conversation = conversation;
    }

    public AppUser getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(
            AppUser utilisateur
    ) {
        this.utilisateur = utilisateur;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(
            LocalDateTime dateAjout
    ) {
        this.dateAjout = dateAjout;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getDateDerniereLecture() {
        return dateDerniereLecture;
    }

    public void setDateDerniereLecture(
            LocalDateTime dateDerniereLecture
    ) {
        this.dateDerniereLecture = dateDerniereLecture;
    }
}