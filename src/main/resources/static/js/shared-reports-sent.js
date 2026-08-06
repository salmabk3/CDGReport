document.addEventListener(
    "DOMContentLoaded",
    function () {

        const messagePartage =
            document.getElementById(
                "messagePartage"
            );

        const compteur =
            document.getElementById(
                "shareMessageCounter"
            );

        const formulaire =
            document.querySelector(
                ".share-report-form"
            );

        const dateExpiration =
            document.getElementById(
                "dateExpiration"
            );

        function mettreAJourCompteur() {

            if (!messagePartage || !compteur) {
                return;
            }

            compteur.textContent =
                messagePartage.value.length
                + " / 500";
        }

        function definirDateMinimale() {

            if (!dateExpiration) {
                return;
            }

            const maintenant =
                new Date();

            maintenant.setMinutes(
                maintenant.getMinutes()
                - maintenant.getTimezoneOffset()
            );

            const dateMinimale =
                maintenant
                    .toISOString()
                    .slice(0, 16);

            dateExpiration.min =
                dateMinimale;
        }

        if (messagePartage) {

            messagePartage.addEventListener(
                "input",
                mettreAJourCompteur
            );

            mettreAJourCompteur();
        }

        definirDateMinimale();

        if (formulaire) {

            formulaire.addEventListener(
                "reset",
                function () {

                    window.setTimeout(
                        function () {

                            mettreAJourCompteur();
                            definirDateMinimale();
                        },
                        0
                    );
                }
            );
        }
    }
);