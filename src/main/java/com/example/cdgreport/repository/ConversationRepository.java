package com.example.cdgreport.repository;

import com.example.cdgreport.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    @Query("""
        SELECT c
        FROM Conversation c
        WHERE c.typeConversation = 'PRIVEE'
          AND (
              SELECT COUNT(pc)
              FROM ParticipantConversation pc
              WHERE pc.conversation = c
                AND pc.actif = true
          ) = 2
          AND EXISTS (
              SELECT pc1
              FROM ParticipantConversation pc1
              WHERE pc1.conversation = c
                AND pc1.utilisateur.idUtilisateur = :idUtilisateur1
                AND pc1.actif = true
          )
          AND EXISTS (
              SELECT pc2
              FROM ParticipantConversation pc2
              WHERE pc2.conversation = c
                AND pc2.utilisateur.idUtilisateur = :idUtilisateur2
                AND pc2.actif = true
          )
        """)
    Optional<Conversation> trouverConversationPriveeExistante(
            @Param("idUtilisateur1")
            Long idUtilisateur1,

            @Param("idUtilisateur2")
            Long idUtilisateur2
    );
}