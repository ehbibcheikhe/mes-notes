# Réponses A

## 1. Requête du formulaire

Le navigateur envoie une requête de formulaire HTML vers la même adresse :

```http
POST /mes-reclamations HTTP/1.1
Host: localhost:8080
Content-Type: application/x-www-form-urlencoded
Content-Length: 66

etudiant=3&noteId=1&motif=La+question+2+%C3%A9tait+hors+programme.
```

La requête `curl` vers l'API utilise JSON :

```bash
curl -i -X POST http://localhost:8080/api/reclamations \
  -H 'Content-Type: application/json' \
  -d '{"etudiantId":3,"noteId":1,"motif":"La question 2 était hors programme."}'
```

Elle produit cette requête HTTP :

```http
POST /api/reclamations HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Content-Length: 74

{"etudiantId":3,"noteId":1,"motif":"La question 2 était hors programme."}
```

## 2. Pourquoi un formulaire HTML ne peut-il pas envoyer de JSON ?

Un formulaire HTML standard encode ses données en
`application/x-www-form-urlencoded`, en `multipart/form-data` ou en
`text/plain`. Il ne propose pas l'encodage `application/json`. Pour envoyer du
JSON, la page doit utiliser JavaScript avec `fetch` ou `XMLHttpRequest`, puis
définir explicitement `Content-Type: application/json`.

## 3. Que se passerait-il si l'étudiant appuyait sur F5 après un dépôt sans redirection ?

Le navigateur réémettrait la dernière requête POST. Cela créerait une seconde
soumission du même formulaire. Avec la contrainte d'unicité, la seconde
réclamation serait refusée avec un conflit HTTP 409. La redirection
Post/Redirect/Get fait que F5 rejoue seulement la requête GET de la page,
donc aucun nouveau dépôt n'est effectué.

## 4. Pourquoi confier l'unicité à la contrainte plutôt qu'à un SELECT COUNT(*) ?

Un `SELECT COUNT(*)` puis une insertion ne sont pas atomiques. Deux requêtes
peuvent lire toutes les deux zéro réclamation avant qu'une insertion ne soit
validée. La contrainte `UNIQUE` est vérifiée par la base au moment de
l'insertion ; elle garantit qu'une seule ligne peut exister pour une note,
même lorsque les dépôts sont concurrents.

## 5. Accès à la page et session par cookie

La page actuelle ne protège pas l'accès : l'URL contient directement
`etudiant=4`, donc n'importe quel visiteur peut changer ce paramètre et
consulter la page de l'étudiant 4. L'API fournie ne résout pas ce problème
d'identité : elle vérifie que la note appartient à l'`etudiantId` fourni pour
un dépôt, mais elle ne vérifie pas l'identité de la personne qui fait la
requête. Le paramètre `etudiant` reste donc une donnée choisie par le client.

Avec une session par cookie, le serveur devrait conserver l'identifiant
étudiant côté session et utiliser un identifiant de session aléatoire dans le
cookie. Ce cookie devrait avoir au minimum les attributs `HttpOnly`, `Secure`
et `SameSite=Lax` ou `SameSite=Strict`; `Path=/` est aussi adapté à
l'application. `HttpOnly` empêche JavaScript de lire le cookie, `Secure`
impose HTTPS et `SameSite` limite l'envoi automatique du cookie lors d'une
requête cross-site. Le cookie ne doit pas contenir directement l'identifiant
étudiant ni être lisible/modifiable par le navigateur.

Le formulaire reste exposé au CSRF parce qu'un navigateur envoie
automatiquement les cookies associés au site sur une requête POST créée depuis
un autre site. Un formulaire HTML externe peut ainsi produire une requête
`application/x-www-form-urlencoded` vers `/mes-reclamations`. La vérification
d'un token CSRF aléatoire, associé à la session et inclus dans le formulaire,
doit compléter les attributs du cookie; `SameSite` réduit le risque mais ne
doit pas être la seule défense.

## 6. Données, échappement et MVC

La page reçoit ses notes depuis `NoteDao`, puis ses réclamations depuis
`DepotDao`. Les données de la table peuvent venir de plusieurs acteurs : le
motif est saisi par l'étudiant, tandis que le statut et la réponse sont
produits par l'enseignant. Toutes ces valeurs viennent de la base, donc aucune
ne doit être considérée comme sûre simplement parce qu'elle est stockée.

Avec `${r.motif}` sans `<c:out>`, JSP écrit la valeur directement dans la
réponse HTML. Si le motif contient par exemple une balise `<script>` ou
`<img onerror="...">`, le navigateur pourrait interpréter ce contenu comme du
HTML ou du JavaScript. `<c:out>` échappe les caractères HTML et affiche la
valeur comme du texte.

Dans cette page, `NoteDao` et `DepotDao` jouent le rôle de modèle d'accès aux
données. `MesReclamationsServlet` joue le rôle de contrôleur : il lit les
paramètres, appelle les DAO, prépare les attributs et choisit la vue.
`WEB-INF/mes-reclamations.jsp` joue le rôle de vue : elle présente les données
avec JSTL et échappe les valeurs.
