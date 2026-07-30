package com.example.cdgreport.controller;

import com.example.cdgreport.dto.ConversationResume;
import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Conversation;
import com.example.cdgreport.entity.Message;
import com.example.cdgreport.entity.ParticipantConversation;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.service.MessagerieService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.RapportRepository;

import java.util.List;

@Controller
@RequestMapping("/messagerie")
public class MessagerieController {

    private final MessagerieService messagerieService;
    private final AppUserRepository appUserRepository;
    private final RapportRepository rapportRepository;

    public MessagerieController(
            MessagerieService messagerieService,
            AppUserRepository appUserRepository,
            RapportRepository rapportRepository
    ) {
        this.messagerieService = messagerieService;
        this.appUserRepository = appUserRepository;
        this.rapportRepository = rapportRepository;
    }

    /**
     * Affiche la page principale
     * de la messagerie.
     */
    @GetMapping
    public String afficherMessagerie(
            Authentication authentication,
            Model model
    ) {

        String usernameAd =
                authentication.getName();

        try {

            List<ConversationResume> conversations =
                    messagerieService
                            .trouverResumesConversations(
                                    usernameAd
                            );

            List<AppUser> utilisateurs =
                    appUserRepository
                            .findAllByOrderByNomAscPrenomAsc()
                            .stream()
                            .filter(utilisateur ->
                                    utilisateur.getUsernameAd() != null
                                            && !utilisateur
                                            .getUsernameAd()
                                            .equalsIgnoreCase(
                                                    usernameAd
                                            )
                            )
                            .toList();

            model.addAttribute(
                    "conversations",
                    conversations
            );

            model.addAttribute(
                    "utilisateurs",
                    utilisateurs
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            model.addAttribute(
                    "messageErreur",
                    "Impossible de charger les conversations : "
                            + exception.getMessage()
            );

            model.addAttribute(
                    "conversations",
                    List.of()
            );

            model.addAttribute(
                    "utilisateurs",
                    List.of()
            );
        }

        model.addAttribute(
                "usernameConnecte",
                usernameAd
        );

        return "messagerie/index";
    }

    /**
     * Crée ou ouvre une conversation privée.
     */
    @PostMapping("/conversations")
    public String creerConversation(
            @RequestParam("idUtilisateur")
            Long idUtilisateur,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            Conversation conversation =
                    messagerieService
                            .creerConversationPrivee(
                                    authentication.getName(),
                                    idUtilisateur
                            );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Conversation ouverte avec succès."
            );

            return "redirect:/messagerie/conversations/"
                    + conversation.getIdConversation();

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );

            return "redirect:/messagerie";
        }
    }

    /**
     * Affiche une conversation
     * avec ses messages.
     */
    @GetMapping("/conversations/{id}")
    public String afficherConversation(
            @PathVariable("id")
            Long idConversation,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes
    ) {

        String usernameAd =
                authentication.getName();

        try {

            Conversation conversation =
                    messagerieService
                            .trouverConversationAutorisee(
                                    idConversation,
                                    usernameAd
                            );

            List<Message> messages =
                    messagerieService
                            .trouverMessages(
                                    idConversation,
                                    usernameAd
                            );

            List<ParticipantConversation> participants =
                    messagerieService
                            .trouverParticipants(
                                    idConversation,
                                    usernameAd
                            );

            AppUser autreParticipant =
                    messagerieService
                            .trouverAutreParticipant(
                                    idConversation,
                                    usernameAd
                            );

            List<Rapport> rapportsPartageables =
                    rapportRepository
                            .findByStatutOrderByDateResultatDesc(
                                    "DISPONIBLE"
                            );

            model.addAttribute(
                    "conversation",
                    conversation
            );

            model.addAttribute(
                    "messages",
                    messages
            );

            model.addAttribute(
                    "participants",
                    participants
            );

            model.addAttribute(
                    "autreParticipant",
                    autreParticipant
            );

            model.addAttribute(
                    "usernameConnecte",
                    usernameAd
            );
            model.addAttribute(
                    "rapportsPartageables",
                    rapportsPartageables
            );

            return "messagerie/conversation";

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );

            return "redirect:/messagerie";
        }
    }

    /**
     * Envoie un message texte.
     */
    @PostMapping(
            "/conversations/{id}/messages"
    )
    public String envoyerMessage(
            @PathVariable("id")
            Long idConversation,

            @RequestParam("contenu")
            String contenu,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            messagerieService
                    .envoyerMessageTexte(
                            idConversation,
                            authentication.getName(),
                            contenu
                    );

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return "redirect:/messagerie/conversations/"
                + idConversation;
    }

    @PostMapping(
            "/conversations/{id}/rapports"
    )
    public String partagerRapport(
            @PathVariable("id")
            Long idConversation,

            @RequestParam("idRapport")
            Long idRapport,

            @RequestParam("formatExport")
            String formatExport,

            @RequestParam(
                    name = "commentaire",
                    required = false
            )
            String commentaire,

            Authentication authentication,

            RedirectAttributes redirectAttributes
    ) {

        try {

            messagerieService.partagerRapport(
                    idConversation,
                    authentication.getName(),
                    idRapport,
                    formatExport,
                    commentaire
            );

            redirectAttributes.addFlashAttribute(
                    "messageSucces",
                    "Rapport partagé avec succès."
            );

        } catch (
                IllegalArgumentException
                | SecurityException exception
        ) {

            redirectAttributes.addFlashAttribute(
                    "messageErreur",
                    exception.getMessage()
            );
        }

        return "redirect:/messagerie/conversations/"
                + idConversation;
    }
}