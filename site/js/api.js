// Adresse de l'API
const API = "http://localhost:3000";

// Récupérer le jeton de connexion
function jeton() {
    return sessionStorage.getItem("jeton");
}

// Envoyer une requête à l'API
async function appeler(chemin, { methode = "GET", corps } = {}) {

    const options = {
        method: methode,
        headers: {}
    };

    // Ajouter le jeton dans les en-têtes
    if (jeton()) {
        options.headers.Authorization = `Bearer ${jeton()}`;
    }

    // Envoyer les données au format JSON
    if (corps !== undefined) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(corps);
    }

    const rep = await fetch(API + chemin, options);

    // Si le jeton est expiré ou invalide
    if (rep.status === 401 && chemin !== "/api/auth/connexion") {
        sessionStorage.clear();
        location.href = "index.html";
        return;
    }

    const donnees = rep.status === 204 ? null : await rep.json();

    // Gestion des erreurs HTTP
    if (!rep.ok) {
        const err = new Error(donnees.message);
        err.statut = rep.status;
        err.champs = donnees.champs;
        throw err;
    }

    return donnees;
}
