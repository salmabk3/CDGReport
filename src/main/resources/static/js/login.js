document.addEventListener("DOMContentLoaded", function () {

    const passwordInput =
        document.getElementById("password");

    const toggleButton =
        document.getElementById("togglePassword");

    if (!passwordInput || !toggleButton) {
        return;
    }

    toggleButton.addEventListener("click", function () {

        const isPassword =
            passwordInput.type === "password";

        passwordInput.type =
            isPassword ? "text" : "password";

        toggleButton.textContent =
            isPassword ? "Masquer" : "Afficher";
    });
});