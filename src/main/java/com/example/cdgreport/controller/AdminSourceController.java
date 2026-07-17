package com.example.cdgreport.controller;

import com.example.cdgreport.entity.SourceDonnees;
import com.example.cdgreport.repository.SourceDonneesRepository;
import com.example.cdgreport.service.SourceConnectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AdminSourceController {

    private final SourceDonneesRepository sourceDonneesRepository;
    private final SourceConnectionService sourceConnectionService;

    public AdminSourceController(
            SourceDonneesRepository sourceDonneesRepository,
            SourceConnectionService sourceConnectionService
    ) {
        this.sourceDonneesRepository = sourceDonneesRepository;
        this.sourceConnectionService = sourceConnectionService;
    }

    /**
     * Affiche toutes les sources enregistrées dans SOURCE_DONNEES.
     */
    @GetMapping("/admin/sources")
    public String afficherSources(Model model) {

        List<SourceDonnees> sources =
                sourceDonneesRepository.findAll();

        model.addAttribute("sources", sources);

        return "admin/sources";
    }

    /**
     * Teste la connexion d'une source.
     */
    @PostMapping("/admin/sources/{id}/tester")
    public String testerConnexion(
            @PathVariable("id") Long idSource,
            RedirectAttributes redirectAttributes
    ) {
        try {
            boolean connexionValide =
                    sourceConnectionService.testerConnexion(idSource);

            if (connexionValide) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Connexion à la source réussie."
                );
            } else {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "La connexion à la source a échoué."
                );
            }

        } catch (Exception exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/sources";
    }
}