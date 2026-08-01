package com.example.cdgreport.controller;

import com.example.cdgreport.service.MessagerieService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelController {

    private final MessagerieService messagerieService;

    public GlobalModelController(
            MessagerieService messagerieService
    ) {
        this.messagerieService =
                messagerieService;
    }

    @ModelAttribute("nombreMessagesNonLus")
    public long ajouterNombreMessagesNonLus(
            Authentication authentication
    ) {

        if (
                authentication == null
                        || !authentication.isAuthenticated()
                        || authentication.getName() == null
        ) {
            return 0;
        }

        try {

            return messagerieService
                    .compterMessagesNonLus(
                            authentication.getName()
                    );

        } catch (Exception exception) {

            return 0;
        }
    }
}