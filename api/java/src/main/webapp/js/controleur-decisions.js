document.addEventListener("DOMContentLoaded", () => {
    const filtre = document.querySelector("#matiere");
    const zone = document.querySelector("#cartes");

    filtre.addEventListener("change", () => {
        Vue.afficher(Modele.reclamations, filtre.value);
    });

    zone.addEventListener("submit", async (event) => {
        const formulaire = event.target.closest("form[data-id]");
        if (!formulaire) {
            return;
        }

        event.preventDefault();
        const id = Number(formulaire.dataset.id);
        const donnees = new FormData(formulaire);
        const corps = {
            statut: donnees.get("statut"),
            reponse: donnees.get("reponse")
        };

        const nouvelleValeur = donnees.get("nouvelleValeur");
        if (nouvelleValeur !== "") {
            corps.nouvelleValeur = Number(nouvelleValeur);
        }

        try {
            await Modele.decider(id, corps);
            await Modele.charger();
            Vue.afficherFiltre(Modele.reclamations);
            Vue.afficher(Modele.reclamations, filtre.value);
            Vue.message("Décision enregistrée.");
        } catch (erreur) {
            Vue.afficherErreurs(id, erreur.champs || {});
            Vue.message(erreur.message, true);
        }
    });

    charger();

    async function charger() {
        try {
            await Modele.charger();
            Vue.afficherFiltre(Modele.reclamations);
            Vue.afficher(Modele.reclamations, filtre.value);
        } catch (erreur) {
            Vue.message(erreur.message, true);
        }
    }
});
