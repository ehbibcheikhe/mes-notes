// Vérifier la connexion
if (!sessionStorage.getItem("jeton")) {
    location.href = "index.html";
}

// Récupérer les éléments HTML
const formulaireSaisie = document.querySelector("#saisie");
const selectEtudiant = document.querySelector("#etudiantId");
const messageSaisie = document.querySelector("#message");

// Charger la liste des étudiants
async function chargerEtudiants() {

    try {

        const etudiants = await appeler("/api/etudiants");

        // Supprimer les anciennes options
        selectEtudiant.replaceChildren();

        // Ajouter une option pour chaque étudiant
        etudiants.forEach(function (etudiant) {

            const option = document.createElement("option");

            option.value = etudiant.id;
            option.textContent =
                etudiant.nom || ("Étudiant " + etudiant.id);

            selectEtudiant.append(option);

        });

    } catch (err) {

        messageSaisie.textContent = err.message;

    }

}

// Envoyer une nouvelle note
formulaireSaisie.addEventListener("submit", async function (event) {

    event.preventDefault();

    messageSaisie.textContent = "";

    const etudiantId = Number(
        document.querySelector("#etudiantId").value
    );

    const matiereId = Number(
        document.querySelector("#matiereId").value
    );

    const valeur = Number(
        document.querySelector("#valeur").value
    );

    const commentaire =
        document.querySelector("#commentaire").value;

    try {

        const donnees = await appeler("/api/notes", {
            methode: "POST",
            corps: {
                etudiantId: etudiantId,
                matiereId: matiereId,
                valeur: valeur,
                commentaire: commentaire
            }
        });

        // Afficher le succès
        messageSaisie.textContent =
            "Note publiée (n° " + donnees.id + ")";

        // Vider le formulaire
        formulaireSaisie.reset();

    } catch (err) {

        // Afficher les erreurs
        if (err.statut === 400 && err.champs) {

            messageSaisie.textContent =
                Object.entries(err.champs)
                    .map(function ([champ, erreur]) {
                        return champ + " : " + erreur;
                    })
                    .join(" | ");

        } else {

            messageSaisie.textContent = err.message;

        }

    }

});

// Charger les étudiants au démarrage
chargerEtudiants();
