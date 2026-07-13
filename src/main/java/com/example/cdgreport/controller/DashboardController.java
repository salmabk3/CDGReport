package com.example.cdgreport.controller;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.service.AppUserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final AppUserService appUserService;

    public DashboardController(
            AppUserService appUserService
    ) {
        this.appUserService = appUserService;
    }

    /*
     * Cette route est appelée après la connexion.
     * Elle vérifie les groupes AD de l'utilisateur
     * puis le redirige vers le bon dashboard.
     */
    @GetMapping("/dashboard")
    public String redirectDashboard(
            Authentication authentication
    ) {

        boolean isAdmin = authentication
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("APP_ADMINS"::equals);

        if (isAdmin) {
            return "redirect:/admin/dashboard";
        }

        return "redirect:/user/dashboard";
    }

    /*
     * Tableau de bord de l'employé.
     */
    @GetMapping("/user/dashboard")
    public String userDashboard(
            Authentication authentication,
            Model model
    ) {

        AppUser user = appUserService.findByUsernameAd(
                authentication.getName()
        );

        model.addAttribute("user", user);
        model.addAttribute(
                "authorities",
                authentication.getAuthorities()
        );

        return "user/dashboard";
    }

    /*
     * Tableau de bord réservé à la DSI.
     */
    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            Authentication authentication,
            Model model
    ) {

        AppUser user = appUserService.findByUsernameAd(
                authentication.getName()
        );

        model.addAttribute("user", user);
        model.addAttribute(
                "authorities",
                authentication.getAuthorities()
        );

        return "admin/dashboard";
    }
}