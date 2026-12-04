function ecouterLeFlux() {
    const flux = new EventSource(`${API}/api/flux?jeton=${encodeURIComponent(jeton())}`);

    flux.addEventListener("note.publiee", (e) => {
        const note = JSON.parse(e.data);
        // قم بإضافة النقطة إلى النموذج، ثم حدّث العرض، وعرض رسالة تنبيه
        Modele.ajouter(note);
        rafraichir();
        Vue.annoncer(`Nouvelle note en ${Modele.nomMatiere(note.matiereId)} : ${note.valeur}/20`);
    });

    flux.onerror = () => Vue.erreur("Connexion au direct perdue, nouvelle tentative...");
    flux.onopen = () => Vue.erreur("");
}
