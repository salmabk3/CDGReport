document.addEventListener("DOMContentLoaded", function () {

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

    const listeMessages =
        document.querySelector(
            ".messages-container"
        );

    if (listeMessages) {

        listeMessages.scrollTop =
            listeMessages.scrollHeight;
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

    if (messageInput && compteur) {

        function mettreAJourChamp() {

            compteur.textContent =
                messageInput.value.length
                + " / 2000";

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

                    const formulaire =
                        messageInput.closest(
                            "form"
                        );

                    if (
                        formulaire
                        && messageInput
                            .value
                            .trim() !== ""
                    ) {
                        formulaire.requestSubmit();
                    }
                }
            }
        );

        mettreAJourChamp();
    }
});

/* =========================
   MODALE DE PARTAGE
   ========================= */

const boutonOuvertureRapport =
    document.getElementById("openReportModal");

const modaleRapport =
    document.getElementById("reportModal");

const boutonsFermetureRapport =
    document.querySelectorAll(
        "[data-close-report-modal]"
    );

function ouvrirModaleRapport() {

    if (!modaleRapport) {
        return;
    }

    modaleRapport.classList.add("is-open");
    modaleRapport.setAttribute(
        "aria-hidden",
        "false"
    );

    document.body.classList.add(
        "modal-open"
    );
}

function fermerModaleRapport() {

    if (!modaleRapport) {
        return;
    }

    modaleRapport.classList.remove("is-open");
    modaleRapport.setAttribute(
        "aria-hidden",
        "true"
    );

    document.body.classList.remove(
        "modal-open"
    );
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