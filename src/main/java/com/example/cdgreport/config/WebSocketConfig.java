package com.example.cdgreport.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;


@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer{

    //Configurer les destinations utilisées par le broker STOMP
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry){

        //destinations envoyés directement à un utilisateur précis
        //le client s'abonnera à /user/queue/messagerie
        registry.enableSimpleBroker("/queue","/topic");
        /*
         * Préfixe réservé aux éventuels messages
         * envoyés du navigateur vers le serveur.
         */

        registry.setApplicationDestinationPrefixes("/app");
        //préfixe pour les mssg privés
        registry.setUserDestinationPrefix("/user");

    }
    //endpoint utilisé pour établir la connexion Websocket
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry){
        registry.addEndpoint("/ws").setAllowedOriginPatterns("http://localhost:*","http://127.0.0.1");

    }
}
