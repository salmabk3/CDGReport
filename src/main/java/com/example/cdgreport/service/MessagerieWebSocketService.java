package com.example.cdgreport.service;

import com.example.cdgreport.dto.MessageWebSocketEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessagerieWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public MessagerieWebSocketService(
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Envoie un événement privé à un utilisateur.
     *
     * Le navigateur de cet utilisateur doit être
     * abonné à /user/queue/messagerie.
     */
    public void envoyerNotification(
            String usernameDestinataire,
            MessageWebSocketEvent evenement
    ) {

        if (
                usernameDestinataire == null
                        || usernameDestinataire.isBlank()
                        || evenement == null
        ) {
            return;
        }

        messagingTemplate.convertAndSendToUser(
                usernameDestinataire,
                "/queue/messagerie",
                evenement
        );
    }
}