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
