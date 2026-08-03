document.addEventListener(
    "DOMContentLoaded",
    function () {

        /* =========================
           RECHERCHE DES CONVERSATIONS
           ========================= */

        const champRecherche =
            document.getElementById(
                "conversationSearch"
            );

        const conversations =
            document.querySelectorAll(
                ".conversation-item"
            );

        if (champRecherche) {

            champRecherche.addEventListener(
                "input",
                function () {

                    const recherche =
                        champRecherche.value
                            .trim()
                            .toLowerCase();

                    conversations.forEach(
                        function (conversation) {

                            const nomContact =
                                conversation
                                    .dataset
                                    .contact
                                    ?.toLowerCase()
                                ?? "";

                            conversation.style.display =
                                nomContact.includes(
                                    recherche
                                )
                                    ? "flex"
                                    : "none";
                        }
                    );
                }
            );
        }

        /* =========================
           DÉFILEMENT VERS LE DERNIER MESSAGE
           ========================= */

        const conteneurMessages =
            document.getElementById(
                "messagesContainer"
            );

        if (conteneurMessages) {

            conteneurMessages.scrollTop =
                conteneurMessages.scrollHeight;
        }

        /* =========================
           CHAMP DE MESSAGE
           ========================= */

        const messageInput =
            document.getElementById(
                "messageInput"
            );

        const compteur =
            document.getElementById(
                "messageCharacterCount"
            );

        const messageForm =
            document.getElementById(
                "messageForm"
            );

        const boutonEnvoyer =
            messageForm
                ? messageForm.querySelector(
                    ".message-send-button"
                )
                : null;

        function mettreAJourChamp() {

            if (!messageInput) {
                return;
            }

            if (compteur) {

                compteur.textContent =
                    messageInput.value.length
                    + " / 2000";
            }

            /*
             * Réinitialise la hauteur avant
             * de l'adapter au contenu.
             */
            messageInput.style.height =
                "auto";

            messageInput.style.height =
                Math.min(
                    messageInput.scrollHeight,
                    140
                )
                + "px";
        }

        if (messageInput) {

            messageInput.addEventListener(
                "input",
                mettreAJourChamp
            );

            /*
             * Entrée envoie le message.
             * Maj + Entrée ajoute une nouvelle ligne.
             */
            messageInput.addEventListener(
                "keydown",
                function (event) {

                    if (
                        event.key === "Enter"
                        && !event.shiftKey
                    ) {

                        event.preventDefault();

                        if (
                            messageForm
                            && messageInput
                                .value
                                .trim() !== ""
                        ) {
                            messageForm.requestSubmit();
                        }
                    }
                }
            );

            mettreAJourChamp();
        }

        /* =========================
           ENVOI DYNAMIQUE DU MESSAGE
           ========================= */

        if (
            messageForm
            && messageInput
            && boutonEnvoyer
        ) {

            messageForm.addEventListener(
                "submit",
                async function (event) {

                    /*
                     * Empêche le formulaire classique
                     * et donc le rechargement de la page.
                     */
                    event.preventDefault();

                    const contenu =
                        messageInput.value.trim();

                    if (contenu === "") {
                        return;
                    }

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

                        afficherErreurMessage(
                            "Impossible d'envoyer le message."
                        );

                        return;
                    }

                    const csrfToken =
                        csrfTokenElement.content;

                    const csrfHeader =
                        csrfHeaderElement.content;

                    const donnees =
                        new URLSearchParams();

                    donnees.append(
                        "contenu",
                        contenu
                    );

                    try {

                        boutonEnvoyer.disabled =
                            true;

                        boutonEnvoyer.textContent =
                            "Envoi...";

                        const reponse =
                            await fetch(
                                messageForm.action,
                                {
                                    method: "POST",

                                    headers: {
                                        [csrfHeader]:
                                        csrfToken,

                                        "Content-Type":
                                            "application/x-www-form-urlencoded;charset=UTF-8",

                                        "Accept":
                                            "application/json"
                                    },

                                    body:
                                        donnees.toString()
                                }
                            );

                        if (!reponse.ok) {

                            let messageErreur =
                                "Impossible d'envoyer le message.";

                            try {

                                const typeContenu =
                                    reponse.headers.get(
                                        "content-type"
                                    );

                                if (
                                    typeContenu
                                    && typeContenu.includes(
                                        "application/json"
                                    )
                                ) {

                                    const erreurJson =
                                        await reponse.json();

                                    if (
                                        erreurJson.message
                                    ) {
                                        messageErreur =
                                            erreurJson.message;
                                    }

                                } else {

                                    const erreurTexte =
                                        await reponse.text();

                                    if (
                                        erreurTexte
                                        && erreurTexte
                                            .trim() !== ""
                                    ) {
                                        messageErreur =
                                            erreurTexte;
                                    }
                                }

                            } catch (
                                erreurLecture
                                ) {

                                console.error(
                                    "Impossible de lire la réponse d'erreur :",
                                    erreurLecture
                                );
                            }

                            throw new Error(
                                messageErreur
                            );
                        }

                        /*
                         * Le contrôleur retourne le message
                         * enregistré sous forme de JSON.
                         */
                        const evenement =
                            await reponse.json();

                        /*
                         * Cette fonction est définie dans
                         * messagerie-websocket.js.
                         */
                        if (
                            typeof ajouterMessageEnvoye
                            === "function"
                        ) {

                            ajouterMessageEnvoye(
                                evenement
                            );

                        } else {

                            console.error(
                                "La fonction ajouterMessageEnvoye est introuvable."
                            );
                        }

                        /*
                         * Vide le champ après réussite.
                         */
                        messageInput.value =
                            "";

                        mettreAJourChamp();

                        supprimerErreurMessage();

                    } catch (erreur) {

                        console.error(
                            "Erreur lors de l'envoi du message :",
                            erreur
                        );

                        afficherErreurMessage(
                            erreur.message
                            || "Le message n'a pas pu être envoyé."
                        );

                    } finally {

                        boutonEnvoyer.disabled =
                            false;

                        boutonEnvoyer.textContent =
                            "Envoyer";

                        messageInput.focus();
                    }
                }
            );
        }

        /* =========================
           MODALE DE PARTAGE
           ========================= */

        const boutonOuvertureRapport =
            document.getElementById(
                "openReportModal"
            );

        const modaleRapport =
            document.getElementById(
                "reportModal"
            );

        const boutonsFermetureRapport =
            document.querySelectorAll(
                "[data-close-report-modal]"
            );

        function ouvrirModaleRapport() {

            if (!modaleRapport) {
                return;
            }

            modaleRapport.classList.add(
                "is-open"
            );

            modaleRapport.setAttribute(
                "aria-hidden",
                "false"
            );

            document.body.classList.add(
                "modal-open"
            );

            /*
             * Place le curseur sur la sélection
             * du rapport après l'ouverture.
             */
            const selectRapport =
                document.getElementById(
                    "rapportPartage"
                );

            if (selectRapport) {
                selectRapport.focus();
            }
        }

        function fermerModaleRapport() {

            if (!modaleRapport) {
                return;
            }

            modaleRapport.classList.remove(
                "is-open"
            );

            modaleRapport.setAttribute(
                "aria-hidden",
                "true"
            );

            document.body.classList.remove(
                "modal-open"
            );

            if (boutonOuvertureRapport) {
                boutonOuvertureRapport.focus();
            }
        }

        if (boutonOuvertureRapport) {

            boutonOuvertureRapport.addEventListener(
                "click",
                ouvrirModaleRapport
            );
        }

        boutonsFermetureRapport.forEach(
            function (bouton) {

                bouton.addEventListener(
                    "click",
                    fermerModaleRapport
                );
            }
        );

        document.addEventListener(
            "keydown",
            function (event) {

                if (
                    event.key === "Escape"
                    && modaleRapport
                    && modaleRapport
                        .classList
                        .contains("is-open")
                ) {
                    fermerModaleRapport();
                }
            }
        );
    }
);

/* =========================
   AFFICHAGE DES ERREURS
   ========================= */

function afficherErreurMessage(
    message
) {

    let alerte =
        document.getElementById(
            "dynamicMessageError"
        );

    if (!alerte) {

        alerte =
            document.createElement(
                "div"
            );

        alerte.id =
            "dynamicMessageError";

        alerte.className =
            "alert alert-error";

        const conversationPage =
            document.querySelector(
                ".conversation-page"
            );

        const conversationHeader =
            document.querySelector(
                ".conversation-header"
            );

        if (
            conversationPage
            && conversationHeader
        ) {

            conversationHeader.insertAdjacentElement(
                "afterend",
                alerte
            );
        }
    }

    alerte.textContent =
        message;
}

function supprimerErreurMessage() {

    const alerte =
        document.getElementById(
            "dynamicMessageError"
        );

    if (alerte) {
        alerte.remove();
    }
}