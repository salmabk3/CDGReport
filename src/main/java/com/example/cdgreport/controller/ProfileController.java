package com.example.cdgreport.controller;

import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.service.AppUserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final AppUserService appUserService;

    public ProfileController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/profile")
    public String profile(
            Authentication authentication,
            Model model) {

        AppUser appUser = appUserService.findByUsernameAd(
                authentication.getName()
        );

        model.addAttribute("user", appUser);
        model.addAttribute(
                "authorities",
                authentication.getAuthorities()
        );

        return "profile";
    }
}