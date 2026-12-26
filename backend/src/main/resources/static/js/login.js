const passwordInput = document.querySelector("#password");
const visibilityButton = document.querySelector(".visibilite-mot-de-passe");

if (passwordInput instanceof HTMLInputElement && visibilityButton instanceof HTMLButtonElement) {
    const eyeSlash = visibilityButton.querySelector(".oeil-barre");

    visibilityButton.addEventListener("click", () => {
        const isVisible = passwordInput.type === "text";
        passwordInput.type = isVisible ? "password" : "text";
        visibilityButton.setAttribute("aria-pressed", String(!isVisible));
        visibilityButton.setAttribute(
            "aria-label",
            isVisible ? "Afficher le mot de passe" : "Masquer le mot de passe"
        );

        if (eyeSlash instanceof SVGElement) {
            eyeSlash.hidden = isVisible;
        }
    });
}
