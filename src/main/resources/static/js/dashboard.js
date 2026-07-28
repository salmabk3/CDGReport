document.addEventListener("DOMContentLoaded", function () {

    /*
     * =========================
     * OUVERTURE DES MENUS SIDEBAR
     * =========================
     */

    const menuButtons =
        document.querySelectorAll(
            ".sidebar-menu-button"
        );

    menuButtons.forEach(function (button) {

        button.addEventListener(
            "click",
            function () {

                const menu =
                    button.closest(
                        ".sidebar-menu"
                    );

                if (!menu) {
                    return;
                }

                menu.classList.toggle(
                    "open"
                );

                const isOpen =
                    menu.classList.contains(
                        "open"
                    );

                button.setAttribute(
                    "aria-expanded",
                    String(isOpen)
                );
            }
        );
    });

    /*
     * =========================
     * CLASSEMENT DSI
     * =========================
     */

    const radiosModeMenuDsi =
        document.querySelectorAll(
            'input[name="modeMenu"].mode-menu-dsi'
        );

    const blocMenuExistantDsi =
        document.getElementById(
            "blocMenuExistantDsi"
        );

    const blocNouveauMenuDsi =
        document.getElementById(
            "blocNouveauMenuDsi"
        );

    const selectMenuDsi =
        document.getElementById(
            "idMenu"
        );

    const champNouveauMenuDsi =
        document.getElementById(
            "nouveauLibelleMenu"
        );

    const champSousMenuDsi =
        document.getElementById(
            "libelleSousMenu"
        );

    /*
     * Le script dashboard.js est utilisé sur plusieurs pages.
     * Si la page ne contient pas le formulaire DSI,
     * on ne fait rien.
     */
    if (radiosModeMenuDsi.length > 0) {

        function mettreAJourModeMenuDsi() {

            const radioSelectionne =
                document.querySelector(
                    'input[name="modeMenu"].mode-menu-dsi:checked'
                );

            if (!radioSelectionne) {
                return;
            }

            const modeMenu =
                radioSelectionne.value;

            /*
             * Mode : MENU EXISTANT
             */
            if (modeMenu === "EXISTANT") {

                if (blocMenuExistantDsi) {
                    blocMenuExistantDsi.hidden =
                        false;
                }

                if (blocNouveauMenuDsi) {
                    blocNouveauMenuDsi.hidden =
                        true;
                }

                if (selectMenuDsi) {
                    selectMenuDsi.required =
                        true;
                }

                if (champNouveauMenuDsi) {
                    champNouveauMenuDsi.required =
                        false;

                    champNouveauMenuDsi.value =
                        "";
                }
            }

            /*
             * Mode : NOUVEAU MENU
             */
            if (modeMenu === "NOUVEAU") {

                if (blocMenuExistantDsi) {
                    blocMenuExistantDsi.hidden =
                        true;
                }

                if (blocNouveauMenuDsi) {
                    blocNouveauMenuDsi.hidden =
                        false;
                }

                if (selectMenuDsi) {
                    selectMenuDsi.required =
                        false;

                    selectMenuDsi.value =
                        "";
                }

                if (champNouveauMenuDsi) {
                    champNouveauMenuDsi.required =
                        true;
                }
            }

            /*
             * Le sous-menu reste obligatoire
             * dans les deux modes.
             */
            if (champSousMenuDsi) {
                champSousMenuDsi.required =
                    true;
            }
        }

        radiosModeMenuDsi.forEach(
            function (radio) {

                radio.addEventListener(
                    "change",
                    mettreAJourModeMenuDsi
                );
            }
        );

        /*
         * Applique la bonne structure
         * dès le chargement de la page.
         */
        mettreAJourModeMenuDsi();
    }
});
/* =========================
   FERMETURE DU MENU EXPORT
   ========================= */
document.addEventListener("click", function (event) {

    const menusExport =
        document.querySelectorAll(".export-menu");

    menusExport.forEach(function (menu) {

        /*
         * Si le menu est ouvert et que le clic
         * a eu lieu en dehors du menu,
         * on le ferme.
         */
        if (
            menu.open
            && !menu.contains(event.target)
        ) {
            menu.removeAttribute("open");
        }
    });
});