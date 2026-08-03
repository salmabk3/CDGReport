package com.example.cdgreport.service;

import com.example.cdgreport.dto.ConversationResume;
import com.example.cdgreport.dto.MessageWebSocketEvent;
import com.example.cdgreport.entity.AppUser;
import com.example.cdgreport.entity.Conversation;
import com.example.cdgreport.entity.Message;
import com.example.cdgreport.entity.ParticipantConversation;
import com.example.cdgreport.entity.Rapport;
import com.example.cdgreport.repository.AppUserRepository;
import com.example.cdgreport.repository.ConversationRepository;
import com.example.cdgreport.repository.MessageRepository;
import com.example.cdgreport.repository.ParticipantConversationRepository;
import com.example.cdgreport.repository.RapportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class MessagerieService {

    private static final int TAILLE_MAX_MESSAGE = 2000;
    private static final int TAILLE_MAX_COMMENTAIRE = 1000;

    private final ConversationRepository conversationRepository;
    private final ParticipantConversationRepository participantRepository;
    private final MessageRepository messageRepository;
    private final AppUserRepository appUserRepository;
    private final RapportRepository rapportRepository;
    private final MessagerieWebSocketService messagerieWebSocketService;

    public MessagerieService(
            ConversationRepository conversationRepository,
            ParticipantConversationRepository participantRepository,
            MessageRepository messageRepository,
            AppUserRepository appUserRepository,
            RapportRepository rapportRepository,
            MessagerieWebSocketService messagerieWebSocketService
    ) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.messageRepository = messageRepository;
        this.appUserRepository = appUserRepository;
        this.rapportRepository = rapportRepository;
        this.messagerieWebSocketService = messagerieWebSocketService;
    }

    /**
     * Crée une conversation privée entre deux utilisateurs.
     * Si elle existe déjà, elle est retournée.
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

        if (
                createur.getIdUtilisateur()
                        .equals(
                                autreUtilisateur.getIdUtilisateur()
                        )
        ) {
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

        LocalDateTime maintenant =
                LocalDateTime.now();

        Conversation conversation =
                new Conversation();

        conversation.setTypeConversation(
                "PRIVEE"
        );

        conversation.setDateCreation(
                maintenant
        );

        conversation.setDateDerniereActivite(
                maintenant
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
     * Retourne une conversation uniquement
     * si l'utilisateur y participe.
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

        return trouverConversation(
                idConversation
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

        String contenuNettoye =
                contenu == null
                        ? ""
                        : contenu.trim();

        if (contenuNettoye.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message ne peut pas être vide."
            );
        }

        if (
                contenuNettoye.length()
                        > TAILLE_MAX_MESSAGE
        ) {
            throw new IllegalArgumentException(
                    "Le message ne peut pas dépasser "
                            + TAILLE_MAX_MESSAGE
                            + " caractères."
            );
        }

        Conversation conversation =
                trouverConversation(
                        idConversation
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
                contenuNettoye
        );

        /*
         * saveAndFlush force l'enregistrement immédiat
         * avant le calcul des messages non lus.
         */
        Message messageEnregistre =
                messageRepository.saveAndFlush(
                        message
                );

        mettreAJourDerniereActivite(
                conversation
        );

        /*
         * Envoie une notification WebSocket
         * aux autres participants.
         */
        notifierParticipants(
                conversation,
                messageEnregistre,
                usernameExpediteur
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
     * Retourne l'autre participant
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
     * Prépare les résumés affichés
     * dans la liste des conversations.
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
                            creerApercuDernierMessage(
                                    dernierMessage
                            );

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

                    long nombreMessagesNonLus =
                            messageRepository
                                    .compterMessagesNonLusConversation(
                                            conversation.getIdConversation(),
                                            usernameConnecte,
                                            participation.getDateDerniereLecture()
                                    );

                    return new ConversationResume(
                            conversation.getIdConversation(),
                            autreUtilisateur.getNom(),
                            autreUtilisateur.getPrenom(),
                            autreUtilisateur.getUsernameAd(),
                            contenuDernierMessage,
                            dernierMessagePersonnel,
                            dateAffichee,
                            nombreMessagesNonLus
                    );
                })
                .filter(conversationResume ->
                        conversationResume != null
                )
                .toList();
    }

    /**
     * Partage un rapport dans une conversation.
     */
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
                          .toUpperCase(
                                  Locale.ROOT
                          );

        verifierFormatExport(
                formatNormalise
        );

        String commentaireNettoye =
                commentaire == null
                        ? ""
                        : commentaire.trim();

        if (
                commentaireNettoye.length()
                        > TAILLE_MAX_COMMENTAIRE
        ) {
            throw new IllegalArgumentException(
                    "Le commentaire ne peut pas dépasser "
                            + TAILLE_MAX_COMMENTAIRE
                            + " caractères."
            );
        }

        Conversation conversation =
                trouverConversation(
                        idConversation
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

        verifierAutorisationPartageRapport(
                rapport,
                expediteur
        );

        if (
                rapport.getStatut() == null
                        || !"DISPONIBLE"
                        .equalsIgnoreCase(
                                rapport.getStatut()
                        )
        ) {
            throw new IllegalArgumentException(
                    "Seuls les rapports disponibles peuvent être partagés."
            );
        }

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
                messageRepository.saveAndFlush(
                        message
                );

        mettreAJourDerniereActivite(
                conversation
        );

        /*
         * Envoie une notification WebSocket
         * aux autres participants.
         */
        notifierParticipants(
                conversation,
                messageEnregistre,
                usernameExpediteur
        );

        return messageEnregistre;
    }

    /**
     * Compte le nombre total de messages non lus
     * pour l'utilisateur connecté.
     */
    @Transactional(readOnly = true)
    public long compterMessagesNonLus(
            String usernameAd
    ) {

        if (
                usernameAd == null
                        || usernameAd.isBlank()
        ) {
            return 0;
        }

        return messageRepository
                .compterMessagesNonLus(
                        usernameAd
                );
    }

    /**
     * Marque une conversation comme lue.
     */
    @Transactional
    public void marquerConversationCommeLue(
            Long idConversation,
            String usernameAd
    ) {

        verifierParticipation(
                idConversation,
                usernameAd
        );

        ParticipantConversation participation =
                participantRepository
                        .findByConversationIdConversationAndUtilisateurUsernameAdAndActifTrue(
                                idConversation,
                                usernameAd
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Participation à la conversation introuvable."
                                )
                        );

        participation.setDateDerniereLecture(
                LocalDateTime.now()
        );

        participantRepository.save(
                participation
        );
    }

    /**
     * Transforme un message enregistré
     * en objet DTO utilisable par JavaScript
     * et par WebSocket.
     */
    @Transactional(readOnly = true)
    public MessageWebSocketEvent creerEvenementMessage(Message message) {

        if(message == null) {
            throw new IllegalArgumentException("Le message est obligatoire");
        }

        MessageWebSocketEvent evenement= new MessageWebSocketEvent();
        evenement.setTypeEvenement("NOUVEAU_MESSAGE");
        evenement.setIdMessage(message.getIdMessage());
        evenement.setTypeMessage(message.getTypeMessage());
        evenement.setContenu(message.getContenu());
        evenement.setDateEnvoi(message.getDateEnvoi());

        //infos de la conversation
        if (message.getConversation() !=null){
            evenement.setIdConversation(message.getConversation().getIdConversation());

        }

        //infos de l'expéditeur
        AppUser expediteur=message.getExpediteur();

        if(expediteur!=null){
            evenement.setUsernameExpediteur(expediteur.getUsernameAd());

            String prenom= expediteur.getPrenom()==null ? "" : expediteur.getPrenom().trim();
            String nom=expediteur.getNom()==null ? "" : expediteur.getNom().trim();

            evenement.setNomExpediteur((prenom+" "+nom).trim());

        }

        //infos du rapport lorsque le message contient un rapport
        if(message.getRapport() !=null){
            evenement.setIdRapport(message.getRapport().getIdRapport());
            evenement.setTitreRapport(message.getRapport().getTitre());
            evenement.setFormatExport(message.getFormatExport());

        }

        return evenement;

    }



    /**
     * Envoie une notification WebSocket
     * à tous les autres participants actifs.
     */
    private void notifierParticipants(
            Conversation conversation,
            Message message,
            String usernameExpediteur
    ) {

        if (
                conversation == null
                        || conversation.getIdConversation() == null
                        || message == null
                        || usernameExpediteur == null
                        || usernameExpediteur.isBlank()
        ) {
            return;
        }

        List<ParticipantConversation> participants =
                participantRepository
                        .findByConversationIdConversationAndActifTrue(
                                conversation.getIdConversation()
                        );

        for (ParticipantConversation participation : participants) {

            if (
                    participation == null
                            || participation.getUtilisateur() == null
            ) {
                continue;
            }

            AppUser destinataire =
                    participation.getUtilisateur();

            String usernameDestinataire =
                    destinataire.getUsernameAd();

            /*
             * Ignore les participants incorrects
             * ainsi que l'expéditeur du message.
             */
            if (
                    usernameDestinataire == null
                            || usernameDestinataire.isBlank()
                            || usernameDestinataire.equalsIgnoreCase(
                            usernameExpediteur
                    )
            ) {
                continue;
            }

            /*
             * Création du DTO commun contenant
             * les informations du message,
             * de l'expéditeur et du rapport éventuel.
             */
            MessageWebSocketEvent evenement =
                    creerEvenementMessage(
                            message
                    );

            /*
             * Compte tous les messages non lus
             * du destinataire.
             */
            long totalNonLus =
                    messageRepository
                            .compterMessagesNonLus(
                                    usernameDestinataire
                            );

            /*
             * Compte les messages non lus
             * uniquement dans cette conversation.
             */
            long nonLusConversation =
                    messageRepository
                            .compterMessagesNonLusConversation(
                                    conversation.getIdConversation(),
                                    usernameDestinataire,
                                    participation.getDateDerniereLecture()
                            );

            evenement.setNombreTotalNonLus(
                    totalNonLus
            );

            evenement.setNombreNonLusConversation(
                    nonLusConversation
            );

            /*
             * Envoie l'événement uniquement
             * à l'utilisateur destinataire.
             */
            messagerieWebSocketService
                    .envoyerNotification(
                            usernameDestinataire,
                            evenement
                    );
        }
    }

    /**
     * Vérifie l'autorisation de partage :
     *
     * EMPLOYE : doit être le demandeur.
     * DSI : doit être le traitant.
     */
    private void verifierAutorisationPartageRapport(
            Rapport rapport,
            AppUser expediteur
    ) {

        if (
                rapport == null
                        || expediteur == null
                        || expediteur.getUsernameAd() == null
        ) {
            throw new SecurityException(
                    "Partage du rapport non autorisé."
            );
        }

        String usernameExpediteur =
                expediteur.getUsernameAd();

        boolean estDsi =
                "DSI".equalsIgnoreCase(
                        expediteur.getTypeUtilisateur()
                );

        if (estDsi) {

            boolean estTraitant =
                    rapport.getTraitant() != null
                            && rapport
                            .getTraitant()
                            .getUsernameAd() != null
                            && rapport
                            .getTraitant()
                            .getUsernameAd()
                            .equalsIgnoreCase(
                                    usernameExpediteur
                            );

            if (!estTraitant) {
                throw new SecurityException(
                        "Vous ne pouvez partager que les rapports que vous avez traités."
                );
            }

        } else {

            boolean estDemandeur =
                    rapport.getDemandeur() != null
                            && rapport
                            .getDemandeur()
                            .getUsernameAd() != null
                            && rapport
                            .getDemandeur()
                            .getUsernameAd()
                            .equalsIgnoreCase(
                                    usernameExpediteur
                            );

            if (!estDemandeur) {
                throw new SecurityException(
                        "Vous ne pouvez partager que vos propres rapports."
                );
            }
        }
    }

    /**
     * Vérifie le format d'export choisi.
     */
    private void verifierFormatExport(
            String formatExport
    ) {

        boolean formatValide =
                "CSV".equals(formatExport)
                        || "EXCEL".equals(formatExport)
                        || "PDF".equals(formatExport);

        if (!formatValide) {
            throw new IllegalArgumentException(
                    "Format d’export invalide."
            );
        }
    }

    /**
     * Produit l'aperçu du dernier message.
     */
    private String creerApercuDernierMessage(
            Message dernierMessage
    ) {

        if (dernierMessage == null) {
            return "Aucun message";
        }

        if (
                dernierMessage.getRapport() != null
                        && (
                        dernierMessage.getContenu() == null
                                || dernierMessage
                                .getContenu()
                                .isBlank()
                )
        ) {
            return "Rapport partagé : "
                    + dernierMessage
                    .getRapport()
                    .getTitre();
        }

        if (
                dernierMessage.getContenu() != null
                        && !dernierMessage
                        .getContenu()
                        .isBlank()
        ) {
            return dernierMessage.getContenu();
        }

        return "Nouveau message";
    }

    /**
     * Met à jour la date de dernière activité.
     */
    private void mettreAJourDerniereActivite(
            Conversation conversation
    ) {

        conversation.setDateDerniereActivite(
                LocalDateTime.now()
        );

        conversationRepository.saveAndFlush(
                conversation
        );
    }

    /**
     * Vérifie que l'utilisateur participe
     * activement à la conversation.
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
     * Recherche une conversation par son identifiant.
     */
    private Conversation trouverConversation(
            Long idConversation
    ) {

        return conversationRepository
                .findById(idConversation)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conversation introuvable."
                        )
                );
    }

    /**
     * Recherche un utilisateur grâce à son
     * username Active Directory.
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

        LocalDateTime maintenant =
                LocalDateTime.now();

        ParticipantConversation participant =
                new ParticipantConversation();

        participant.setConversation(
                conversation
        );

        participant.setUtilisateur(
                utilisateur
        );

        participant.setDateAjout(
                maintenant
        );

        participant.setDateDerniereLecture(
                maintenant
        );

        participant.setActif(true);

        return participant;
    }
}