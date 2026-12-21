const Modele = {
    reclamations: [],

    async charger() {
        const reponse = await fetch("/api/decisions", {
            headers: { Accept: "application/json" }
        });
        const donnees = await reponse.json();
        if (!reponse.ok) {
            throw this._erreur(donnees, reponse.status);
        }
        this.reclamations = donnees;
    },

    async decider(id, corps) {
        const reponse = await fetch(`/api/decisions/${id}`, {
            method: "PUT",
            headers: {
                Accept: "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(corps)
        });
        const donnees = await reponse.json();
        if (!reponse.ok) {
            throw this._erreur(donnees, reponse.status);
        }
        return donnees;
    },

    _erreur(donnees, statut) {
        const erreur = new Error(donnees.message || "Erreur de requête.");
        erreur.statut = statut;
        erreur.champs = donnees.champs || {};
        return erreur;
    }
};
