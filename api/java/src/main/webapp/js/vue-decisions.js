const Vue = {
    afficherFiltre(reclamations) {
        const select = document.querySelector("#matiere");
        const valeurCourante = select.value;
        const matieres = new Map();

        for (const reclamation of reclamations) {
            matieres.set(reclamation.matiereId,
                reclamation.matiereIntitule);
        }

        select.replaceChildren();
        select.append(this._option("", "Toutes les matières"));
        for (const [id, intitule] of matieres) {
            select.append(this._option(String(id), intitule));
        }
        if ([...matieres.keys()].some((id) =>
            String(id) === valeurCourante)) {
            select.value = valeurCourante;
        }
    },

    afficher(reclamations, matiereId) {
        const zone = document.querySelector("#cartes");
        zone.replaceChildren();

        const liste = matiereId ?
            reclamations.filter((r) => String(r.matiereId) === matiereId) :
            reclamations;

        for (const reclamation of liste) {
            zone.append(this._carte(reclamation));
        }
    },

    afficherErreurs(id, champs) {
        const formulaire = document.querySelector(
            `#cartes form[data-id="${id}"]`);
        if (!formulaire) {
            return;
        }

        for (const erreur of formulaire.querySelectorAll("[data-erreur]")) {
            erreur.textContent = "";
        }
        for (const [champ, message] of Object.entries(champs)) {
            const erreur = formulaire.querySelector(
                `[data-erreur="${champ}"]`);
            if (erreur) {
                erreur.textContent = message;
            }
        }
    },

    message(texte, estErreur = false) {
        const message = document.querySelector("#message");
        message.textContent = texte;
        message.classList.toggle("erreur", estErreur);
    },

    _carte(reclamation) {
        const article = document.createElement("article");
        article.className = "carte";

        const titre = document.createElement("h2");
        titre.textContent = reclamation.matiereIntitule;

        const etudiant = this._paragraphe(
            `Étudiant ${reclamation.etudiantId}`);
        const note = this._paragraphe(
            `Note actuelle : ${reclamation.noteValeur}/20`);
        const motif = this._paragraphe(reclamation.motif);
        const date = this._paragraphe(
            `Déposée le ${new Date(reclamation.deposeeLe).toLocaleString("fr-FR")}`);

        const formulaire = document.createElement("form");
        formulaire.dataset.id = reclamation.id;
        formulaire.append(
            this._champStatut(reclamation.id),
            this._champValeur(reclamation.id),
            this._champReponse(reclamation.id),
            this._bouton()
        );

        article.append(titre, etudiant, note, motif, date, formulaire);
        return article;
    },

    _champStatut(id) {
        const conteneur = document.createElement("div");
        const label = document.createElement("label");
        label.htmlFor = `statut-${id}`;
        label.textContent = "Décision";
        const select = document.createElement("select");
        select.id = `statut-${id}`;
        select.name = "statut";
        select.required = true;
        select.append(
            this._option("acceptee", "Accepter"),
            this._option("refusee", "Refuser")
        );
        conteneur.append(label, select,
            this._erreur("statut"));
        return conteneur;
    },

    _champValeur(id) {
        const conteneur = document.createElement("div");
        const label = document.createElement("label");
        label.htmlFor = `nouvelleValeur-${id}`;
        label.textContent = "Nouvelle note (facultative)";
        const input = document.createElement("input");
        input.id = `nouvelleValeur-${id}`;
        input.name = "nouvelleValeur";
        input.type = "number";
        input.min = "0";
        input.max = "20";
        input.step = "0.01";
        conteneur.append(label, input,
            this._erreur("nouvelleValeur"));
        return conteneur;
    },

    _champReponse(id) {
        const conteneur = document.createElement("div");
        const label = document.createElement("label");
        label.htmlFor = `reponse-${id}`;
        label.textContent = "Réponse";
        const textarea = document.createElement("textarea");
        textarea.id = `reponse-${id}`;
        textarea.name = "reponse";
        textarea.required = true;
        textarea.maxLength = 500;
        conteneur.append(label, textarea,
            this._erreur("reponse"));
        return conteneur;
    },

    _bouton() {
        const bouton = document.createElement("button");
        bouton.type = "submit";
        bouton.textContent = "Enregistrer la décision";
        return bouton;
    },

    _paragraphe(texte) {
        const paragraphe = document.createElement("p");
        paragraphe.textContent = texte;
        return paragraphe;
    },

    _erreur(champ) {
        const erreur = document.createElement("p");
        erreur.className = "erreur-champ";
        erreur.dataset.erreur = champ;
        return erreur;
    },

    _option(valeur, texte) {
        const option = document.createElement("option");
        option.value = valeur;
        option.textContent = texte;
        return option;
    }
};
