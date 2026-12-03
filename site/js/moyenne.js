// Vérifier si l'utilisateur est connecté
if (!sessionStorage.getItem("jeton")) {
    location.href = "index.html";
}

// Récupérer les éléments HTML
const message = document.querySelector("#message");
const affichageMoyenne = document.querySelector("#moyenne");
const affichageResultat = document.querySelector("#resultat");

// Récupérer les informations de l'utilisateur
const utilisateur = JSON.parse(
    sessionStorage.getItem("utilisateur")
);

// Charger la moyenne de l'étudiant
async function chargerMoyenne() {

    try {

        const id = utilisateur.id;

        const donnees = await appeler(
            "/api/etudiants/" + id + "/moyenne"
        );

        // Afficher la moyenne
        affichageMoyenne.textContent =
            "Moyenne : " + donnees.moyenne;

        // Afficher le résultat
        affichageResultat.textContent =
            "Résultat : " + donnees.resultat;

    } catch (err) {

        message.textContent = err.message;

    }
}

// Exécuter la fonction
chargerMoyenne();
