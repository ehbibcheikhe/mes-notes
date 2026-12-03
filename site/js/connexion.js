const formulaire = document.querySelector("#connexion");
const message = document.querySelector("#message");

formulaire.addEventListener("submit", async function (event) {

    event.preventDefault();

    message.textContent = "";

    const email = document.querySelector("#email").value;
    const motDePasse = document.querySelector("#mdp").value;

    try {

        const donnees = await appeler("/api/auth/connexion", {
            methode: "POST",
            corps: {
                email: email,
                motDePasse: motDePasse
            }
        });

        // Enregistrer le jeton et l'utilisateur
        sessionStorage.setItem("jeton", donnees.jeton);

        sessionStorage.setItem(
            "utilisateur",
            JSON.stringify(donnees.utilisateur)
        );

        // Redirection selon le rôle
        if (donnees.utilisateur.role === "enseignant") {
            location.href = "saisie.html";
        } else {
            location.href = "mes-notes.html";
        }

    } catch (err) {

        message.textContent = err.message;

    }

});
