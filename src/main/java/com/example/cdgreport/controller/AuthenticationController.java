package com.example.cdgreport.controller;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.service.AppUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

//tester les informations de l’utilisateur déjà authentifié
@RestController
public class AuthenticationController {

    private final AppUserService appUserService;

    public AuthenticationController(
            AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/public/hello")
    public String publicHello() {
        return "La route publique fonctionne";
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(
            Authentication authentication) {

        AppUser appUser =
                appUserService.findByUsernameAd(
                        authentication.getName()
                );

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("usernameAd", appUser.getUsernameAd());
        result.put("nom", appUser.getNom());
        result.put("prenom", appUser.getPrenom());
        result.put("email", appUser.getEmail());
        result.put(
                "typeUtilisateur",
                appUser.getTypeUtilisateur()
        );
        result.put("idService", appUser.getIdService());
        result.put(
                "authorities",
                authentication.getAuthorities()
        );

        return result;
    }
}