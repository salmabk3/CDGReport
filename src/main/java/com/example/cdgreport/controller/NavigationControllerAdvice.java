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

    public NavigationControllerAdvice(MenuService menuService) {
        this.menuService = menuService;
    }

    @ModelAttribute("navigationMenus")
    public List<Menu> chargerMenus(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return List.of();
        }

        return menuService.trouverNavigationUtilisateur(
                authentication.getName()
        );
    }
}