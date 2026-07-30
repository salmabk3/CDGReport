package com.example.cdgreport.repository;

import com.example.cdgreport.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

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
}