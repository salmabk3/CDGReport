package com.example.cdgreport.repository;

import com.example.cdgreport.entity.ParticipantConversation;
import com.example.cdgreport.entity.ParticipantConversationId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ParticipantConversationRepository
        extends JpaRepository<
        ParticipantConversation,
        ParticipantConversationId
        > {

    /**
     * Vérifie qu'un utilisateur participe activement
     * à une conversation.
     */
    boolean existsByConversationIdConversationAndUtilisateurUsernameAdAndActifTrue(
            Long idConversation,
            String usernameAd
    );

    /**
     * Retourne les conversations actives
     * d'un utilisateur, classées par activité récente.
     */
    List<ParticipantConversation>
    findByUtilisateurUsernameAdAndActifTrueOrderByConversationDateDerniereActiviteDesc(
            String usernameAd
    );

    /**
     * Retourne les participants actifs
     * d'une conversation.
     */
    List<ParticipantConversation>
    findByConversationIdConversationAndActifTrue(
            Long idConversation
    );

    Optional<ParticipantConversation>
    findByConversationIdConversationAndUtilisateurUsernameAdAndActifTrue(
            Long idConversation,
            String usernameAd
    );
}