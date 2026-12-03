
// Vérifier si l'utilisateur est connecté
if (!sessionStorage.getItem("jeton")) {
    location.href = "index.html";
}

// Récupérer les éléments HTML
const cartes = document.querySelector("#cartes");
const message = document.querySelector("#message");

// Charger les notes
async function chargerNotes() {

    try {

        // Récupérer les matières et les notes
        const matieres = await appeler("/api/matieres");
        const notes = await appeler("/api/notes");

        // Supprimer les cartes d'exemple
        cartes.replaceChildren();

        // Trouver le nom de la matière
        function nomMatiere(id) {

            const matiere = matieres.find(function (m) {
                return m.id === id;
            });

            return matiere ? matiere.nom : "Matière inconnue";
        }

        // Créer une carte pour chaque note
        notes.forEach(function (n) {

            const carte = document.createElement("article");
            carte.className = "carte";

            // Titre de la matière
            const titre = document.createElement("h2");
            titre.textContent = nomMatiere(n.matiereId);

            // Valeur de la note
            const valeur = document.createElement("p");
            valeur.textContent = n.valeur + "/20";

            // Commentaire
            const commentaire = document.createElement("p");
            commentaire.textContent = n.commentaire || "";

            // Ajouter les éléments à la carte
            carte.append(titre, valeur, commentaire);

            // Vérifier si la note est inférieure à 10
            if (Number(n.valeur) < 10) {

                carte.classList.add("insuffisant");

                const avertissement = document.createElement("p");
                avertissement.textContent = "(insuffisant)";

                carte.append(avertissement);
            }

            // Ajouter la carte à la page
            cartes.append(carte);

        });

    } catch (err) {

        message.textContent = err.message;

    }
}

// Exécuter la fonction
chargerNotes();
