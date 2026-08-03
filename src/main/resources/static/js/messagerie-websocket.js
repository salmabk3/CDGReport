document.addEventListener(
    "DOMContentLoaded",
    function () {

        /*
         * Évite d'ouvrir deux connexions WebSocket
         * si le fichier JavaScript est chargé deux fois.
         */
        if (window.messagerieWebSocketInitialise) {
            return;
        }

        window.messagerieWebSocketInitialise = true;

        if (typeof StompJs === "undefined") {

            console.error(
                "La bibliothèque STOMP n'est pas chargée."
            );

            return;
        }

        const protocole =
            window.location.protocol === "https:"
                ? "wss"
                : "ws";

        const adresseWebSocket =
            protocole
            + "://"
            + window.location.host
            + "/ws";

        const client =
            new StompJs.Client({

                brokerURL: adresseWebSocket,

                reconnectDelay: 5000,

                heartbeatIncoming: 10000,

                heartbeatOutgoing: 10000
            });

        client.onConnect = function () {

            console.log(
                "Connexion WebSocket établie."
            );

            client.subscribe(
                "/user/queue/messagerie",
                function (messageStomp) {

                    try {

                        const evenement =
                            JSON.parse(
                                messageStomp.body
                            );

                        traiterEvenementMessagerie(
                            evenement
                        );

                    } catch (erreur) {

                        console.error(
                            "Événement WebSocket invalide :",
                            erreur
                        );
                    }
                }
            );
        };

        client.onStompError = function (frame) {

            console.error(
                "Erreur STOMP :",
                frame.headers["message"]
            );

            console.error(
                "Détails STOMP :",
                frame.body
            );
        };

        client.onWebSocketError = function (erreur) {

            console.error(
                "Erreur WebSocket :",
                erreur
            );
        };

        client.onWebSocketClose = function () {

            console.warn(
                "Connexion WebSocket fermée."
            );
        };

        client.activate();

        /*
         * Permet éventuellement d'accéder
         * au client depuis la console.
         */
        window.messagerieStompClient =
            client;
    }
);

/**
 * Traite un événement reçu depuis le serveur.
 */
function traiterEvenementMessagerie(evenement) {

    console.log(
        "Événement WebSocket reçu :",
        evenement
    );

    if (
        !evenement
        || evenement.typeEvenement !== "NOUVEAU_MESSAGE"
    ) {
        return;
    }

    /*
     * Recherche uniquement une vraie page
     * de conversation ouverte.
     *
     * On ne recherche pas simplement
     * [data-conversation-id], car la liste
     * des conversations possède aussi cet attribut.
     */
    const conversationPage =
        document.querySelector(
            ".conversation-page[data-conversation-id]"
        );

    const idConversationOuverte =
        conversationPage
            ? Number(
                conversationPage.dataset.conversationId
            )
            : null;

    const idConversationRecue =
        Number(
            evenement.idConversation
        );

    /*
     * L'utilisateur regarde déjà
     * la conversation concernée.
     */
    if (
        idConversationOuverte !== null
        && idConversationOuverte === idConversationRecue
    ) {

        ajouterMessageRecu(
            evenement
        );

        marquerConversationCommeLue(
            idConversationRecue
        );

        return;
    }

    /*
     * L'utilisateur se trouve sur une autre page,
     * sur la liste des conversations ou dans
     * une autre conversation.
     */
    mettreAJourBadgeNavbar(
        evenement.nombreTotalNonLus
    );

    mettreAJourBadgeConversation(
        evenement.idConversation,
        evenement.nombreNonLusConversation
    );

    mettreAJourApercuConversation(
        evenement
    );
}

/**
 * Ajoute directement la nouvelle bulle
 * dans la conversation ouverte.
 */
function ajouterMessageRecu(evenement) {

    const listeMessages =
        document.getElementById(
            "messagesList"
        );

    if (!listeMessages) {
        return;
    }

    /*
     * Empêche l'affichage en double.
     */
    if (evenement.idMessage != null) {

        const messageExistant =
            listeMessages.querySelector(
                '[data-message-id="'
                + CSS.escape(
                    String(evenement.idMessage)
                )
                + '"]'
            );

        if (messageExistant) {
            return;
        }
    }

    /*
     * Supprime l'état vide lorsqu'il s'agit
     * du premier message de la conversation.
     */
    const etatVide =
        document.getElementById(
            "messagesEmptyState"
        );

    if (etatVide) {
        etatVide.remove();
    }

    const ligneMessage =
        document.createElement(
            "article"
        );

    ligneMessage.className =
        "message-row message-row-other";

    if (evenement.idMessage != null) {

        ligneMessage.dataset.messageId =
            String(
                evenement.idMessage
            );
    }

    const bulleMessage =
        document.createElement(
            "div"
        );

    bulleMessage.className =
        "message-bubble";

    /*
     * Nom de l'expéditeur.
     */
    if (
        evenement.nomExpediteur
        && evenement.nomExpediteur.trim() !== ""
    ) {

        const auteur =
            document.createElement(
                "div"
            );

        auteur.className =
            "message-author";

        auteur.textContent =
            evenement.nomExpediteur;

        bulleMessage.appendChild(
            auteur
        );
    }

    /*
     * Texte du message.
     */
    if (
        evenement.contenu
        && evenement.contenu.trim() !== ""
    ) {

        const contenu =
            document.createElement(
                "p"
            );

        /*
         * textContent protège contre
         * l'injection de HTML.
         */
        contenu.textContent =
            evenement.contenu;

        bulleMessage.appendChild(
            contenu
        );
    }

    /*
     * Rapport partagé.
     */
    if (evenement.idRapport != null) {

        const rapport =
            creerBlocRapportPartage(
                evenement
            );

        bulleMessage.appendChild(
            rapport
        );
    }

    /*
     * Date et heure du message.
     */
    const heureMessage =
        document.createElement(
            "div"
        );

    heureMessage.className =
        "message-time";

    const heure =
        document.createElement(
            "span"
        );

    heure.textContent =
        formaterDateMessage(
            evenement.dateEnvoi
        );

    heureMessage.appendChild(
        heure
    );

    bulleMessage.appendChild(
        heureMessage
    );

    ligneMessage.appendChild(
        bulleMessage
    );

    listeMessages.appendChild(
        ligneMessage
    );

    faireDefilerMessagesVersLeBas();
}

/**
 * Ajoute directement la bulle bleue
 * du message envoyé par l'utilisateur connecté.
 */
function ajouterMessageEnvoye(evenement) {

    const listeMessages =
        document.getElementById(
            "messagesList"
        );

    if (!listeMessages) {
        return;
    }

    /*
     * Évite d'ajouter deux fois
     * le même message.
     */
    if (evenement.idMessage != null) {

        const messageExistant =
            listeMessages.querySelector(
                '[data-message-id="'
                + CSS.escape(
                    String(evenement.idMessage)
                )
                + '"]'
            );

        if (messageExistant) {
            return;
        }
    }

    /*
     * Supprime l'état vide.
     */
    const etatVide =
        document.getElementById(
            "messagesEmptyState"
        );

    if (etatVide) {
        etatVide.remove();
    }

    /*
     * Création de la ligne du message.
     */
    const ligneMessage =
        document.createElement(
            "article"
        );

    ligneMessage.className =
        "message-row message-row-own";

    if (evenement.idMessage != null) {

        ligneMessage.dataset.messageId =
            String(
                evenement.idMessage
            );
    }

    /*
     * Création de la bulle bleue.
     */
    const bulleMessage =
        document.createElement(
            "div"
        );

    bulleMessage.className =
        "message-bubble";

    /*
     * Contenu texte.
     */
    if (
        evenement.contenu
        && evenement.contenu.trim() !== ""
    ) {

        const contenu =
            document.createElement(
                "p"
            );

        contenu.textContent =
            evenement.contenu;

        bulleMessage.appendChild(
            contenu
        );
    }

    /*
     * Rapport partagé.
     */
    if (evenement.idRapport != null) {

        const rapport =
            creerBlocRapportPartage(
                evenement
            );

        bulleMessage.appendChild(
            rapport
        );
    }

    /*
     * Date et heure.
     */
    const dateMessage =
        document.createElement(
            "div"
        );

    dateMessage.className =
        "message-time";

    const dateTexte =
        document.createElement(
            "span"
        );

    dateTexte.textContent =
        formaterDateMessage(
            evenement.dateEnvoi
        );

    dateMessage.appendChild(
        dateTexte
    );

    bulleMessage.appendChild(
        dateMessage
    );

    ligneMessage.appendChild(
        bulleMessage
    );

    listeMessages.appendChild(
        ligneMessage
    );

    faireDefilerMessagesVersLeBas();
}

/**
 * Crée le bloc d'un rapport partagé.
 */
function creerBlocRapportPartage(evenement) {

    const rapport =
        document.createElement(
            "div"
        );

    rapport.className =
        "shared-report";

    const icone =
        document.createElement(
            "div"
        );

    icone.className =
        "shared-report-icon";

    icone.textContent =
        "R";

    rapport.appendChild(
        icone
    );

    const informations =
        document.createElement(
            "div"
        );

    informations.className =
        "shared-report-information";

    const titre =
        document.createElement(
            "strong"
        );

    titre.textContent =
        evenement.titreRapport
            ? evenement.titreRapport
            : "Rapport partagé";

    informations.appendChild(
        titre
    );

    if (evenement.formatExport) {

        const format =
            document.createElement(
                "small"
            );

        format.textContent =
            evenement.formatExport;

        informations.appendChild(
            format
        );
    }

    rapport.appendChild(
        informations
    );

    if (
        evenement.idRapport != null
        && evenement.formatExport
    ) {

        const formatNormalise =
            evenement.formatExport
                .trim()
                .toLowerCase();

        const formatsAutorises =
            ["csv", "excel", "pdf"];

        if (
            formatsAutorises.includes(
                formatNormalise
            )
        ) {

            const lien =
                document.createElement(
                    "a"
                );

            lien.className =
                "shared-report-download";

            lien.href =
                "/rapports/"
                + encodeURIComponent(
                    evenement.idRapport
                )
                + "/export/"
                + formatNormalise;

            lien.textContent =
                "Télécharger";

            rapport.appendChild(
                lien
            );
        }
    }

    return rapport;
}

/**
 * Marque la conversation ouverte comme lue.
 */
async function marquerConversationCommeLue(
    idConversation
) {

    const csrfTokenElement =
        document.querySelector(
            'meta[name="_csrf"]'
        );

    const csrfHeaderElement =
        document.querySelector(
            'meta[name="_csrf_header"]'
        );

    if (
        !csrfTokenElement
        || !csrfHeaderElement
    ) {

        console.error(
            "Token CSRF introuvable."
        );

        return;
    }

    const csrfToken =
        csrfTokenElement.content;

    const csrfHeader =
        csrfHeaderElement.content;

    try {

        const reponse =
            await fetch(
                "/messagerie/conversations/"
                + encodeURIComponent(
                    idConversation
                )
                + "/lecture",
                {
                    method: "POST",

                    headers: {
                        [csrfHeader]: csrfToken,
                        "Accept": "application/json"
                    }
                }
            );

        if (!reponse.ok) {

            throw new Error(
                "Erreur HTTP "
                + reponse.status
            );
        }

        const resultat =
            await reponse.json();

        mettreAJourBadgeNavbar(
            resultat.nombreTotalNonLus
        );

    } catch (erreur) {

        console.error(
            "Impossible de marquer la conversation comme lue :",
            erreur
        );
    }
}

/**
 * Met à jour le badge de la navbar.
 */
function mettreAJourBadgeNavbar(nombre) {

    const lienMessagerie =
        document.querySelector(
            ".navbar-messagerie-link"
        );

    if (!lienMessagerie) {
        return;
    }

    let badge =
        lienMessagerie.querySelector(
            ".navbar-unread-badge"
        );

    const nombreNormalise =
        Number(nombre) || 0;

    if (nombreNormalise <= 0) {

        if (badge) {
            badge.remove();
        }

        return;
    }

    if (!badge) {

        badge =
            document.createElement(
                "span"
            );

        badge.className =
            "navbar-unread-badge";

        lienMessagerie.appendChild(
            badge
        );
    }

    badge.textContent =
        nombreNormalise > 99
            ? "99+"
            : String(
                nombreNormalise
            );
}

/**
 * Met à jour le badge d'une conversation
 * dans la liste des conversations.
 */
function mettreAJourBadgeConversation(
    idConversation,
    nombre
) {

    /*
     * On sélectionne seulement une ligne
     * de la liste des conversations.
     */
    const conversation =
        document.querySelector(
            '.conversation-item[data-conversation-id="'
            + CSS.escape(
                String(idConversation)
            )
            + '"]'
        );

    if (!conversation) {
        return;
    }

    let badge =
        conversation.querySelector(
            ".conversation-unread-badge"
        );

    const nombreNormalise =
        Number(nombre) || 0;

    if (nombreNormalise <= 0) {

        if (badge) {
            badge.remove();
        }

        conversation.classList.remove(
            "conversation-item-unread"
        );

        return;
    }

    conversation.classList.add(
        "conversation-item-unread"
    );

    if (!badge) {

        const partieDroite =
            conversation.querySelector(
                ".conversation-right-information"
            );

        if (!partieDroite) {
            return;
        }

        badge =
            document.createElement(
                "span"
            );

        badge.className =
            "conversation-unread-badge";

        partieDroite.appendChild(
            badge
        );
    }

    badge.textContent =
        nombreNormalise > 99
            ? "99+"
            : String(
                nombreNormalise
            );
}

/**
 * Met à jour l'aperçu et l'heure
 * dans la liste des conversations.
 */
function mettreAJourApercuConversation(
    evenement
) {

    const conversation =
        document.querySelector(
            '.conversation-item[data-conversation-id="'
            + CSS.escape(
                String(evenement.idConversation)
            )
            + '"]'
        );

    if (!conversation) {
        return;
    }

    const apercu =
        conversation.querySelector(
            ".conversation-preview"
        );

    if (apercu) {

        /*
         * Le message reçu vient d'un autre utilisateur,
         * donc on ne met pas « Vous : ».
         */
        apercu.replaceChildren();

        const texte =
            document.createElement(
                "span"
            );

        if (
            evenement.contenu
            && evenement.contenu.trim() !== ""
        ) {

            texte.textContent =
                evenement.contenu;

        } else if (evenement.titreRapport) {

            texte.textContent =
                "Rapport partagé : "
                + evenement.titreRapport;

        } else {

            texte.textContent =
                "Nouveau message";
        }

        apercu.appendChild(
            texte
        );
    }

    const heure =
        conversation.querySelector(
            ".conversation-main-line time"
        );

    if (heure) {

        heure.textContent =
            formaterHeureMessage(
                evenement.dateEnvoi
            );
    }

    /*
     * Replace la conversation en tête
     * de la liste.
     */
    const liste =
        document.getElementById(
            "conversationList"
        );

    if (liste) {

        liste.prepend(
            conversation
        );
    }
}

/**
 * Formate uniquement l'heure.
 */
function formaterHeureMessage(dateEnvoi) {

    const date =
        convertirDateServeur(
            dateEnvoi
        );

    return date.toLocaleTimeString(
        "fr-FR",
        {
            hour: "2-digit",
            minute: "2-digit"
        }
    );
}

/**
 * Formate la date complète affichée
 * dans une bulle de message.
 */
function formaterDateMessage(dateEnvoi) {

    const date =
        convertirDateServeur(
            dateEnvoi
        );

    return date.toLocaleString(
        "fr-FR",
        {
            day: "2-digit",
            month: "2-digit",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        }
    );
}

/**
 * Convertit une date envoyée par Spring.
 */
function convertirDateServeur(dateEnvoi) {

    if (!dateEnvoi) {
        return new Date();
    }

    let date =
        new Date(
            dateEnvoi
        );

    /*
     * Certaines dates LocalDateTime peuvent
     * arriver sous forme de tableau :
     * [2026, 8, 1, 19, 30, 0]
     */
    if (
        Array.isArray(dateEnvoi)
        && dateEnvoi.length >= 5
    ) {

        date =
            new Date(
                dateEnvoi[0],
                dateEnvoi[1] - 1,
                dateEnvoi[2],
                dateEnvoi[3],
                dateEnvoi[4],
                dateEnvoi[5] || 0
            );
    }

    if (
        Number.isNaN(
            date.getTime()
        )
    ) {
        return new Date();
    }

    return date;
}

/**
 * Fait défiler la liste vers
 * le dernier message.
 */
function faireDefilerMessagesVersLeBas() {

    const conteneur =
        document.getElementById(
            "messagesContainer"
        );

    if (!conteneur) {
        return;
    }

    conteneur.scrollTo({
        top: conteneur.scrollHeight,
        behavior: "smooth"
    });
}