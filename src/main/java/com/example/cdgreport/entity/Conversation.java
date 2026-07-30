package com.example.cdgreport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "CONVERSATION",
        schema = "dbo"
)
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conversation")
    private Long idConversation;

    @Column(
            name = "type_conversation",
            nullable = false,
            length = 20
    )
    private String typeConversation;

    @Column(
            name = "titre",
            length = 150
    )
    private String titre;

    @Column(
            name = "date_creation",
            nullable = false
    )
    private LocalDateTime dateCreation;

    @Column(
            name = "date_derniere_activite",
            nullable = false
    )
    private LocalDateTime dateDerniereActivite;

    /*
     * Une conversation possède plusieurs participants.
     */
    @OneToMany(
            mappedBy = "conversation",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ParticipantConversation> participants =
            new ArrayList<>();

    /*
     * Une conversation possède plusieurs messages.
     */
    @OneToMany(
            mappedBy = "conversation",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("dateEnvoi ASC")
    private List<Message> messages =
            new ArrayList<>();

    @PrePersist
    public void avantInsertion() {

        LocalDateTime maintenant = LocalDateTime.now();

        if (typeConversation == null
                || typeConversation.isBlank()) {

            typeConversation = "PRIVEE";
        }

        if (dateCreation == null) {
            dateCreation = maintenant;
        }

        if (dateDerniereActivite == null) {
            dateDerniereActivite = maintenant;
        }
    }

    public Long getIdConversation() {
        return idConversation;
    }

    public void setIdConversation(Long idConversation) {
        this.idConversation = idConversation;
    }

    public String getTypeConversation() {
        return typeConversation;
    }

    public void setTypeConversation(String typeConversation) {
        this.typeConversation = typeConversation;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereActivite() {
        return dateDerniereActivite;
    }

    public void setDateDerniereActivite(
            LocalDateTime dateDerniereActivite
    ) {
        this.dateDerniereActivite = dateDerniereActivite;
    }

    public List<ParticipantConversation> getParticipants() {
        return participants;
    }

    public void setParticipants(
            List<ParticipantConversation> participants
    ) {
        this.participants = participants;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }
}