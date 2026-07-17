document.addEventListener("DOMContentLoaded", function () {

    const menuButtons =
        document.querySelectorAll(".sidebar-menu-button");

    menuButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            const menu =
                button.closest(".sidebar-menu");

            if (!menu) {
                return;
            }

            menu.classList.toggle("open");

            const isOpen =
                menu.classList.contains("open");

            button.setAttribute(
                "aria-expanded",
                String(isOpen)
            );
        });
    });

});