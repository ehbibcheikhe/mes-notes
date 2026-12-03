const Vue = {
  afficherNotes(notes, nomMatiere, estInsuffisante) {
    const zone = document.querySelector("#liste-notes");   // adaptez à votre HTML
    zone.replaceChildren();
    for (const n of notes) {
      const carte = document.createElement("article");
      const titre = document.createElement("h2");
      titre.textContent = nomMatiere(n.matiereId);
      const val = document.createElement("p");
      val.textContent = `${n.valeur}/20` + (estInsuffisante(n) ? " (insuffisant)" : "");
      const com = document.createElement("p");
      com.textContent = n.commentaire;
      carte.append(titre, val, com);
      zone.append(carte);
    }
  },
  _minuteur: null,
  annoncer(texte) {
    const b = document.querySelector("#banniere");
    b.textContent = texte;
    b.hidden = false;
    clearTimeout(this._minuteur);
    this._minuteur = setTimeout(() => { b.hidden = true; }, 5000);
  },
  erreur(texte) { document.querySelector("#message").textContent = texte; }
};
