package com.example.cdgreport.controller;

import com.example.cdgreport.entity.Menu;
import com.example.cdgreport.service.MenuService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class NavigationControllerAdvice {

    private final MenuService menuService;

    public NavigationControllerAdvice(
            MenuService menuService
    ) {
        this.menuService = menuService;
    }

    /**
     * Charge les menus personnels de l'utilisateur connecté
     * dans toutes les pages Thymeleaf.
     */
    @ModelAttribute("navigationMenus")
    public List<Menu> chargerMenus(
            Authentication authentication
    ) {
        if (!utilisateurAuthentifie(authentication)) {
            return List.of();
        }

        return menuService.trouverNavigationUtilisateur(
                authentication.getName()
        );
    }

    /**
     * Indique à Thymeleaf si l'utilisateur connecté
     * appartient au groupe APP_ADMINS.
     */
    @ModelAttribute("utilisateurDsi")
    public boolean utilisateurDsi(
            Authentication authentication
    ) {
        if (!utilisateurAuthentifie(authentication)) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "APP_ADMINS".equals(
                                authority.getAuthority()
                        )
                );
    }

    /**
     * Vérifie que l'utilisateur est réellement connecté
     * et qu'il ne s'agit pas de anonymousUser.
     */
    private boolean utilisateurAuthentifie(
            Authentication authentication
    ) {
        return authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(
                authentication.getName()
        );
    }
}