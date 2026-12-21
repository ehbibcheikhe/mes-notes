# Réponses B

## 1. Requête HTTP de la page

Pour accepter la réclamation 1 avec la note 11, la page envoie :

```http
PUT /api/decisions/1 HTTP/1.1
Host: localhost:8080
Accept: application/json
Content-Type: application/json
Content-Length: 75

{"statut":"acceptee","reponse":"Exercice 3 recompté.","nouvelleValeur":11}
```

La réponse attendue est :

```http
HTTP/1.1 200 OK
Content-Type: application/json; charset=UTF-8

{"id":1,"statut":"acceptee"}
```

## 2. Pourquoi PUT ?

`PUT` décrit une modification de la ressource identifiée par `/api/decisions/1`.
Il est adapté à une décision qui remplace l'état de cette réclamation.

La seconde décision renvoie 409, mais la première requête a déjà produit l'état
final. Répéter la même requête ne modifie plus rien : elle est rejetée plutôt
que de créer une seconde décision. Au sens de l'effet sur l'état du serveur,
la route reste donc idempotente, même si la réponse du second appel diffère.
Elle ne serait pas idempotente si une répétition pouvait créer une nouvelle
modification ou une nouvelle donnée.

## 3. Transaction et décisions simultanées

Sans transaction, la mise à jour de la réclamation pourrait réussir pendant
que la mise à jour de la note échoue. La réclamation serait alors traitée
avec une note encore ancienne, ou l'inverse selon l'ordre des opérations.
La transaction garde les deux changements ensemble : commit uniquement après
les deux mises à jour, rollback sinon.

Avec deux enseignants simultanés, `SELECT ... FOR UPDATE` verrouille la ligne
de la réclamation. Le premier enseignant décide et valide. Le second attend
le verrou, relit ensuite le statut et reçoit 409 au lieu de décider une seconde
fois.

## 4. Une seule requête avec jointures

La liste utilise une seule requête avec des jointures entre `reclamation`,
`note` et `matiere`. Cela évite une requête pour chaque réclamation afin de
retrouver sa note et sa matière. Un seul aller-retour au serveur de base est
plus efficace et donne un ensemble cohérent issu de la même requête.

## 5. Réclamation piégée et XSS

La victime est l'enseignant qui ouvre la page. L'auteur du motif est
l'étudiant qui a saisi la balise piégée. Si la page utilisait `innerHTML`,
le navigateur pourrait exécuter la balise au lieu de l'afficher comme du
texte. Son auteur pourrait alors exécuter du JavaScript dans la session de
l'enseignant, lire ou modifier le DOM, effectuer des requêtes avec ses
cookies, ou afficher une fausse information.

La vue utilise `textContent` pour les données provenant de la base. Elle ne
place donc aucune valeur dans une chaîne HTML interprétée par le navigateur.

## 6. Prévenir l'étudiant

Pour une notification serveur vers étudiant sans échange dans l'autre sens,
SSE est le choix le plus simple. Le polling ajoute un délai et des requêtes
inutiles. WebSocket est utile si la conversation doit être bidirectionnelle,
mais elle est plus complexe pour ce seul besoin.

La destination doit être choisie au moment de l'envoi de l'événement. Après
le commit d'une décision, le serveur lit `etudiant_id` de la réclamation et
envoie l'événement uniquement à la session ou au canal SSE de cet étudiant.
Il ne faut pas diffuser une décision à tous les utilisateurs.
