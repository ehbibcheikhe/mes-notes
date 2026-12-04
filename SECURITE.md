
# Registre des failles

## Acteurs

**Légitimes**
- Étudiant : consulte ses notes et sa moyenne.
- Enseignant : saisit et modifie les notes.
- Administrateur : gère les comptes et le serveur.

**Attaquants potentiels**
- Étudiant malveillant : veut modifier ses notes ou lire celles des autres.
- Attaquant externe : veut voler des comptes ou des données.
- Pirate sur le Wi-Fi public : espionne ou détourne le trafic.
- Dépendance compromise (paquet npm) : code malveillant introduit dans le projet.

## Biens à protéger (du plus au moins sensible)

1. Mots de passe et comptes (étudiants, enseignants).
2. Intégrité des notes (qu'elles ne soient pas modifiées sans droit).
3. Confidentialité des notes et des moyennes de chaque étudiant.
4. Droits d'accès de l'espace enseignant.
5. Disponibilité du service (l'application doit rester accessible).

## Points d'entrée

- Page de connexion (index.html) : identifiants.
- Espace enseignant (saisie.html) : saisie des notes.
- API (/api/matieres, etc.) : requêtes directes sans passer par le site.
- Paramètres d'URL (ex. ?annee=2026) : valeurs modifiables par l'utilisateur.
- Réseau : DNS et Wi-Fi public, où le trafic peut être intercepté ou détourné.
- Dépendances : `npm install` exécute du code tiers (chaîne d'approvisionnement). `npm audit` a affiché 0 vulnerabilities, ce qui ne prouve pas que le projet soit sûr.

## Scénarios d'attaque

1. Un étudiant essaie de modifier sa note en appelant directement l'API ou en accédant à saisie.html sans être enseignant.
2. Un attaquant sur le Wi-Fi d'un café falsifie les réponses DNS pour rediriger l'étudiant vers un faux site de connexion et voler son mot de passe.
3. Un attaquant publie ou compromet un paquet npm utilisé par le projet pour exécuter du code malveillant lors de `npm install`.

## Ce que l'API fournie refuse

* **Lecture des notes d'un autre via paramètre (`GET /api/notes?etudiant=4`) :** code obtenu `<code_obtenu>` — l'API refuse l'accès aux notes d'un autre étudiant.
* **Lecture d'une note d'un autre par identifiant (`GET /api/notes/10`) :** code obtenu `<code_obtenu>` — protection contre l'accès direct non autorisé à la ressource (IDOR).
* **Ajout d'une note par un étudiant (`POST /api/notes` avec `valeur: 20`) :** code obtenu `<code_obtenu>` — l'écriture/notation est réservée au rôle enseignant.
* **Accès sans jeton (`GET /api/notes` sans `Authorization`) :** code obtenu `<code_obtenu>` — requête rejetée faute d'authentification.
* **Accès avec jeton tronqué :** code obtenu `<code_obtenu>` — jeton invalide/malformé rejeté par le serveur.
* **Falsification du payload JWT avec signature d'origine (`etudiant` -> `enseignant`) :** code obtenu `<code_obtenu>` — la signature ne correspond plus au payload modifié (la signature garantit l'intégrité et l'authenticité du jeton).
    







## XSS — Étape 8

### 1. Charge utilisée

Nous avons utilisé un commentaire contenant une balise
HTML avec un gestionnaire d'événement onerror.

### 2. Victime

La victime est l'étudiant qui consulte la page mes-notes.html.
Le code est exécuté dans son navigateur lorsque la note
et son commentaire sont affichés avec innerHTML.

### 3. Ce qui a été exposé

Le test local affichait le jeton stocké dans sessionStorage
à l'aide d'une fenêtre alert.

### 4. Cause de la vulnérabilité

La vulnérabilité était causée par l'utilisation de innerHTML
avec des données provenant de l'API, notamment le commentaire.

### 5. Correction

Nous avons remplacé innerHTML par createElement et
textContent dans notes.js.

Les données provenant de l'API sont maintenant affichées
comme du texte et non interprétées comme du code HTML.

### 6. Vérification

Après la correction, nous avons rechargé mes-notes.html.
Le commentaire contenant la charge de test s'affiche
comme du texte et le JavaScript ne s'exécute plus.

### 7. Commit

Correction de la vulnérabilité XSS dans notes.js.



## Temps réel
**Risque :** EventSource ne peut pas envoyer l'en-tête Authorization ; le jeton passe donc
dans l'URL (?jeton=…). Une URL est enregistrée dans : les journaux du serveur, les journaux
des proxys/reverse proxys, l'historique du navigateur, les favoris, et l'en-tête Referer.
Quiconque lit ces journaux peut rejouer le jeton (vérifié avec curl : 200 + notes).
**Solutions :**
1. Cookie HttpOnly + SameSite (+ Secure) : le navigateur l'envoie seul, JavaScript ne peut pas le lire.
2. Ticket à usage unique valable quelques secondes : le front l'obtient via un appel
   authentifié (POST /api/flux/ticket) et le met dans l'URL ; le serveur le détruit
   après la première utilisation, donc le copier plus tard ne sert à rien.





## Temps réel (Server-Sent Events - SSE)
* **Risque :** L'API `EventSource` du navigateur ne permet pas d'envoyer l'en-tête HTTP `Authorization`. Le jeton d'authentification est donc passé en clair dans l'URL (`/api/flux?jeton=...`).
* **Endroits où l'URL est enregistrée :** Journaux d'accès (logs) du serveur web et des proxys, historique de navigation du client, et en-tête HTTP `Referer` si des ressources externes sont chargées. Quiconque accède à ces journaux peut usurper l'identité de l'utilisateur.
* **Solutions :** 
  1. Utiliser un cookie de session sécurisé avec les attributs `HttpOnly` et `SameSite=Strict`.
  2. Générer un ticket aléatoire à usage unique (one-time token) valable uniquement quelques secondes, échangé via une requête `POST` authentifiée par en-tête avant d'ouvrir le flux SSE.

## Injection SQL (API Java)
* **Route vulnérable :** `GET /api/notes?etudiant=...`
* **Charges utiles (Payloads) testées :**
  * `etudiant=abc` : A révélé une erreur SQL brute (`500`) exposant la syntaxe de la requête et le type de base de données (H2).
  * `etudiant=3 OR 1=1` : A contourné le filtre `WHERE` et renvoyé toutes les notes de tous les étudiants de la base.
  * `etudiant=0 UNION SELECT 1,2,3,4, CURRENT_USER` : A permis d'extraire le nom de l'utilisateur de la base de données (`SA`) dans le champ `commentaire` (un attaquant aurait pu lire d'autres tables système).
* **Correction :** Séparation des accès aux données dans `NoteDao`, validation stricte du paramètre en entier (`Integer.parseInt` renvoyant une erreur `400` en cas d'échec), utilisation exclusive de requêtes paramétrées (`PreparedStatement` avec `setInt`), et masquage des détails d'erreurs SQL derrière un message générique `500` (« Erreur interne. »).
* **Commit de correction :** `"Séance 6: Servlets, JDBC et JSP, injection SQL corrigée"`

## XSS côté serveur (JSP)
* **Vulnérabilité :** L'affichage direct des commentaires via `${n.commentaire}` dans `releve.jsp` n'échappe pas les caractères HTML. L'injection de `<img src=x onerror="alert('XSS')">` provoque l'exécution de code JavaScript arbitraire chez quiconque consulte le relevé.
* **Correction :** Utilisation systématique de la balise JSTL `<c:out value="${n.commentaire}"/>` qui convertit automatiquement les caractères spéciaux (`<`, `>`, `&`, `"`) en entités HTML inoffensives.

## Notre API : reste à faire
* **État actuel :** Actuellement, notre API Java (`/api/matieres`, `/api/notes`, `/releve`) n'effectue aucune vérification d'authentification ni d'autorisation : tout appel sans jeton reçoit une réponse `200` (ou `302` lors d'un ajout).
* **Comparaison avec la séance 2 (Attaque 1) :** Cela reproduit exactement la faille IDOR / défaut de contrôle d'accès de la séance 2 : n'importe quel utilisateur anonyme peut lire les notes de n'importe quel étudiant en changeant simplement le paramètre `etudiant=...`, ou même ajouter des notes sans être enseignant. Il reste donc à implémenter un filtre (`@WebFilter`) pour valider le jeton JWT et vérifier les rôles (`enseignant` / `etudiant`).
