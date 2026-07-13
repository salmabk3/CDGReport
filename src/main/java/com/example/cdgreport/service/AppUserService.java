package com.example.cdgreport.service;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.repository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;

    public AppUserService(
            AppUserRepository appUserRepository
    ) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser findByUsernameAd(String usernameAd) {

        String normalizedUsername =
                normalizeUsername(usernameAd);

        return appUserRepository
                .findByUsernameAdIgnoreCase(
                        normalizedUsername
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Utilisateur authentifié dans AD "
                                        + "mais absent de la base : "
                                        + normalizedUsername
                        )
                );
    }

    private String normalizeUsername(String username) {

        String result = username.trim();

        // Exemple : MYCOMPANY\test.user
        if (result.contains("\\")) {
            result = result.substring(
                    result.lastIndexOf("\\") + 1
            );
        }

        // Exemple : test.user@mycompany.local
        if (result.contains("@")) {
            result = result.substring(
                    0,
                    result.indexOf("@")
            );
        }

        return result.toLowerCase();
    }
}