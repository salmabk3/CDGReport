package com.example.cdgreport.service;

import com.example.cdgreport.dto.ConversationResume;
import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Conversation;
import com.example.cdgreport.entity.Message;
import com.example.cdgreport.entity.ParticipantConversation;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.ConversationRepository;
import com.example.cdgreport.repository.MessageRepository;
import com.example.cdgreport.repository.ParticipantConversationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.RapportRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessagerieService {

    private final ConversationRepository conversationRepository;
    private final ParticipantConversationRepository participantRepository;
    private final MessageRepository messageRepository;
    private final AppUserRepository appUserRepository;
    private final RapportRepository rapportRepository;

    public MessagerieService(
            ConversationRepository conversationRepository,
            ParticipantConversationRepository participantRepository,
            MessageRepository messageRepository,
            AppUserRepository appUserRepository,
            RapportRepository rapportRepository
    ) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.messageRepository = messageRepository;
        this.appUserRepository = appUserRepository;
        this.rapportRepository = rapportRepository;
    }

    /**
     * Crée une conversation privée entre deux utilisateurs.
     *
     * Si elle existe déjà, elle est retournée
     * sans créer de doublon.
     */
    @Transactional
    public Conversation creerConversationPrivee(
            String usernameCreateur,
            Long idAutreUtilisateur
    ) {

        AppUser createur =
                trouverUtilisateur(usernameCreateur);

        AppUser autreUtilisateur =
                appUserRepository
                        .findById(idAutreUtilisateur)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Utilisateur destinataire introuvable."
                                )
                        );

        if (createur.getIdUtilisateur()
                .equals(autreUtilisateur.getIdUtilisateur())) {

            throw new IllegalArgumentException(
                    "Vous ne pouvez pas créer une conversation avec vous-même."
            );
        }

        Conversation conversationExistante =
                conversationRepository
                        .trouverConversationPriveeExistante(
                                createur.getIdUtilisateur(),
                                autreUtilisateur.getIdUtilisateur()
                        )
                        .orElse(null);

        if (conversationExistante != null) {
            return conversationExistante;
        }

        Conversation conversation =
                new Conversation();

        conversation.setTypeConversation("PRIVEE");
        conversation.setDateCreation(
                LocalDateTime.now()
        );
        conversation.setDateDerniereActivite(
                LocalDateTime.now()
        );

        conversation =
                conversationRepository.save(
                        conversation
                );

        ParticipantConversation participantCreateur =
                creerParticipant(
                        conversation,
                        createur
                );

        ParticipantConversation participantDestinataire =
                creerParticipant(
                        conversation,
                        autreUtilisateur
                );

        participantRepository.save(
                participantCreateur
        );

        participantRepository.save(
                participantDestinataire
        );

        return conversation;
    }

    /**
     * Retourne une conversation si l'utilisateur
     * y participe activement.
     */
    @Transactional(readOnly = true)
    public Conversation trouverConversationAutorisee(
            Long idConversation,
            String usernameAd
    ) {

        verifierParticipation(
                idConversation,
                usernameAd
        );

        return conversationRepository
                .findById(idConversation)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conversation introuvable."
                        )
                );
    }

    /**
     * Retourne les messages non supprimés
     * d'une conversation.
     */
    @Transactional(readOnly = true)
    public List<Message> trouverMessages(
            Long idConversation,
            String usernameAd
    ) {

        verifierParticipation(
                idConversation,
                usernameAd
        );

        return messageRepository
                .findByConversationIdConversationAndSupprimeFalseOrderByDateEnvoiAsc(
                        idConversation
                );
    }

    /**
     * Envoie un message texte.
     */
    @Transactional
    public Message envoyerMessageTexte(
            Long idConversation,
            String usernameExpediteur,
            String contenu
    ) {

        verifierParticipation(
                idConversation,
                usernameExpediteur
        );

        if (contenu == null || contenu.isBlank()) {

            throw new IllegalArgumentException(
                    "Le message ne peut pas être vide."
            );
        }

        Conversation conversation =
                conversationRepository
                        .findById(idConversation)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Conversation introuvable."
                                )
                        );

        AppUser expediteur =
                trouverUtilisateur(
                        usernameExpediteur
                );

        Message message =
                new Message();

        message.setConversation(
                conversation
        );

        message.setExpediteur(
                expediteur
        );

        message.setTypeMessage(
                "TEXTE"
        );

        message.setContenu(
                contenu.trim()
        );

        Message messageEnregistre =
                messageRepository.save(
                        message
                );

        conversation.setDateDerniereActivite(
                LocalDateTime.now()
        );

        conversationRepository.save(
                conversation
        );

        return messageEnregistre;
    }

    /**
     * Retourne les participants actifs
     * d'une conversation.
     */
    @Transactional(readOnly = true)
    public List<ParticipantConversation> trouverParticipants(
            Long idConversation,
            String usernameAd
    ) {

        verifierParticipation(
                idConversation,
                usernameAd
        );

        return participantRepository
                .findByConversationIdConversationAndActifTrue(
                        idConversation
                );
    }

    /**
     * Retourne l'autre utilisateur
     * d'une conversation privée.
     */
    @Transactional(readOnly = true)
    public AppUser trouverAutreParticipant(
            Long idConversation,
            String usernameConnecte
    ) {

        verifierParticipation(
                idConversation,
                usernameConnecte
        );

        return participantRepository
                .findByConversationIdConversationAndActifTrue(
                        idConversation
                )
                .stream()
                .map(
                        ParticipantConversation::getUtilisateur
                )
                .filter(utilisateur ->
                        utilisateur.getUsernameAd() != null
                                && !utilisateur
                                .getUsernameAd()
                                .equalsIgnoreCase(
                                        usernameConnecte
                                )
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Autre participant introuvable."
                        )
                );
    }

    /**
     * Prépare les données nécessaires
     * pour afficher la liste des conversations.
     */
    @Transactional(readOnly = true)
    public List<ConversationResume> trouverResumesConversations(
            String usernameConnecte
    ) {

        List<ParticipantConversation> participations =
                participantRepository
                        .findByUtilisateurUsernameAdAndActifTrueOrderByConversationDateDerniereActiviteDesc(
                                usernameConnecte
                        );

        return participations
                .stream()
                .map(participation -> {

                    Conversation conversation =
                            participation.getConversation();

                    AppUser autreUtilisateur =
                            participantRepository
                                    .findByConversationIdConversationAndActifTrue(
                                            conversation.getIdConversation()
                                    )
                                    .stream()
                                    .map(
                                            ParticipantConversation::getUtilisateur
                                    )
                                    .filter(utilisateur ->
                                            utilisateur.getUsernameAd() != null
                                                    && !utilisateur
                                                    .getUsernameAd()
                                                    .equalsIgnoreCase(
                                                            usernameConnecte
                                                    )
                                    )
                                    .findFirst()
                                    .orElse(null);

                    /*
                     * Si la conversation ne possède pas
                     * un autre participant actif,
                     * elle est ignorée.
                     */
                    if (autreUtilisateur == null) {
                        return null;
                    }

                    Message dernierMessage =
                            messageRepository
                                    .findFirstByConversationIdConversationAndSupprimeFalseOrderByDateEnvoiDesc(
                                            conversation.getIdConversation()
                                    )
                                    .orElse(null);

                    String contenuDernierMessage =
                            dernierMessage != null
                                    && dernierMessage.getContenu() != null
                                    && !dernierMessage.getContenu().isBlank()
                                    ? dernierMessage.getContenu()
                                    : "Aucun message";

                    boolean dernierMessagePersonnel =
                            dernierMessage != null
                                    && dernierMessage.getExpediteur() != null
                                    && dernierMessage
                                    .getExpediteur()
                                    .getUsernameAd() != null
                                    && dernierMessage
                                    .getExpediteur()
                                    .getUsernameAd()
                                    .equalsIgnoreCase(
                                            usernameConnecte
                                    );

                    LocalDateTime dateAffichee =
                            dernierMessage != null
                                    && dernierMessage.getDateEnvoi() != null
                                    ? dernierMessage.getDateEnvoi()
                                    : conversation.getDateDerniereActivite();

                    return new ConversationResume(
                            conversation.getIdConversation(),
                            autreUtilisateur.getNom(),
                            autreUtilisateur.getPrenom(),
                            autreUtilisateur.getUsernameAd(),
                            contenuDernierMessage,
                            dernierMessagePersonnel,
                            dateAffichee
                    );
                })
                .filter(conversationResume ->
                        conversationResume != null
                )
                .toList();
    }

    /**
     * Vérifie qu'un utilisateur participe activement
     * à une conversation.
     */
    private void verifierParticipation(
            Long idConversation,
            String usernameAd
    ) {

        boolean participe =
                participantRepository
                        .existsByConversationIdConversationAndUtilisateurUsernameAdAndActifTrue(
                                idConversation,
                                usernameAd
                        );

        if (!participe) {

            throw new SecurityException(
                    "Vous n'êtes pas autorisé à accéder à cette conversation."
            );
        }
    }

    /**
     * Recherche un utilisateur
     * par son username Active Directory.
     */
    private AppUser trouverUtilisateur(
            String usernameAd
    ) {

        return appUserRepository
                .findByUsernameAdIgnoreCase(
                        usernameAd
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Utilisateur introuvable."
                        )
                );
    }

    /**
     * Crée la participation d'un utilisateur
     * à une conversation.
     */
    private ParticipantConversation creerParticipant(
            Conversation conversation,
            AppUser utilisateur
    ) {

        ParticipantConversation participant =
                new ParticipantConversation();

        participant.setConversation(
                conversation
        );

        participant.setUtilisateur(
                utilisateur
        );

        participant.setDateAjout(
                LocalDateTime.now()
        );

        participant.setActif(
                true
        );

        return participant;
    }

    @Transactional
    public Message partagerRapport(
            Long idConversation,
            String usernameExpediteur,
            Long idRapport,
            String formatExport,
            String commentaire
    ) {

        verifierParticipation(
                idConversation,
                usernameExpediteur
        );

        if (idRapport == null) {
            throw new IllegalArgumentException(
                    "Vous devez sélectionner un rapport."
            );
        }

        String formatNormalise =
                formatExport == null
                        ? ""
                        : formatExport
                          .trim()
                          .toUpperCase();

        if (
                !formatNormalise.equals("CSV")
                        && !formatNormalise.equals("EXCEL")
                        && !formatNormalise.equals("PDF")
        ) {
            throw new IllegalArgumentException(
                    "Format d’export invalide."
            );
        }

        Conversation conversation =
                conversationRepository
                        .findById(idConversation)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Conversation introuvable."
                                )
                        );

        AppUser expediteur =
                trouverUtilisateur(
                        usernameExpediteur
                );

        Rapport rapport =
                rapportRepository
                        .findById(idRapport)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Rapport introuvable."
                                )
                        );

        if (!"DISPONIBLE".equalsIgnoreCase(
                rapport.getStatut()
        )) {
            throw new IllegalArgumentException(
                    "Seuls les rapports disponibles peuvent être partagés."
            );
        }

        String commentaireNettoye =
                commentaire == null
                        ? ""
                        : commentaire.trim();

        Message message =
                new Message();

        message.setConversation(
                conversation
        );

        message.setExpediteur(
                expediteur
        );

        message.setRapport(
                rapport
        );

        message.setFormatExport(
                formatNormalise
        );

        if (commentaireNettoye.isBlank()) {

            message.setTypeMessage(
                    "RAPPORT"
            );

            message.setContenu(
                    null
            );

        } else {

            message.setTypeMessage(
                    "TEXTE_RAPPORT"
            );

            message.setContenu(
                    commentaireNettoye
            );
        }

        Message messageEnregistre =
                messageRepository.save(
                        message
                );

        conversation.setDateDerniereActivite(
                LocalDateTime.now()
        );

        conversationRepository.save(
                conversation
        );

        return messageEnregistre;
    }
}