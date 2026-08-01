package com.example.cdgreport.repository;

import com.example.cdgreport.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MessageRepository
        extends JpaRepository<Message, Long> {

    /**
     * Retourne les messages non supprimés
     * d'une conversation dans l'ordre chronologique.
     */
    List<Message>
    findByConversationIdConversationAndSupprimeFalseOrderByDateEnvoiAsc(
            Long idConversation
    );

    /**
     * Retourne le dernier message non supprimé
     * d'une conversation.
     */
    Optional<Message>
    findFirstByConversationIdConversationAndSupprimeFalseOrderByDateEnvoiDesc(
            Long idConversation
    );

    /**
     * Compte les messages non supprimés
     * d'une conversation.
     */
    long countByConversationIdConversationAndSupprimeFalse(
            Long idConversation
    );

    @Query("""
    SELECT COUNT(message)
    FROM Message message
    WHERE message.supprime = false
      AND LOWER(message.expediteur.usernameAd)
          <> LOWER(:usernameAd)
      AND EXISTS (
          SELECT participation.id
          FROM ParticipantConversation participation
          WHERE participation.conversation = message.conversation
            AND participation.actif = true
            AND LOWER(participation.utilisateur.usernameAd)
                = LOWER(:usernameAd)
            AND (
                participation.dateDerniereLecture IS NULL
                OR message.dateEnvoi
                    > participation.dateDerniereLecture
            )
      )
""")
    long compterMessagesNonLus(
            @Param("usernameAd")
            String usernameAd
    );

    @Query("""
    SELECT COUNT(message)
    FROM Message message
    WHERE message.conversation.idConversation = :idConversation
      AND message.supprime = false
      AND LOWER(message.expediteur.usernameAd)
          <> LOWER(:usernameAd)
      AND (
          :dateDerniereLecture IS NULL
          OR message.dateEnvoi > :dateDerniereLecture
      )
""")
    long compterMessagesNonLusConversation(
            @Param("idConversation")
            Long idConversation,

            @Param("usernameAd")
            String usernameAd,

            @Param("dateDerniereLecture")
            LocalDateTime dateDerniereLecture
    );
}