## TP 7

### Comparaison TP 6 vs TP 7

| Tâche | TP 6 (Servlet / JDBC manuel) | TP 7 (Spring Boot / Spring Data JPA) |
| :--- | :--- | :--- |
| Choisir la méthode à appeler | Routage manuel dans les servlets (`doGet`, `doPost`, etc.) | Dispatch automatique via `@RestController`, `@GetMapping`, `@PostMapping`, `@PatchMapping`, `@DeleteMapping` |
| Convertir les paramètres | Conversion manuelle (`Long.parseLong`, `Double.parseDouble`, etc.) | Conversion automatique via `@RequestParam`, `@PathVariable`, `@RequestBody` (Jackson) |
| Gérer la connexion | Gestion manuelle de la connexion / `DataSource` / `Base` | Gestion automatique par Spring Boot et le pool de connexions (`application.properties`) |
| Écrire le SQL | Requêtes SQL écrites à la main (`PreparedStatement`) | Requêtes dérivées, JPQL (`@Query`), et génération/exécution SQL via Hibernate |
| Produire le JSON | Sérialisation manuelle des objets/champs en JSON | Sérialisation JSON automatique via Jackson (records / DTOs) |
| Valider | Vérifications manuelles dans le code | Validation déclarative avec Bean Validation (`@Valid`, `@NotNull`, `@DecimalMin`, `@DecimalMax`, `@Digits`, `@Size`) |
| Gérer la transaction | Gestion manuelle (`setAutoCommit`, `commit`, `rollback`) | Gestion déclarative par proxy/AOP via `@Transactional` |

### Éléments clés de synthèse
* **Constructeur `protected` sans argument :** requis par JPA/Hibernate pour instancier les entités via la réflexion et créer des proxies.
* **Données `data.sql` au redémarrage :** avec `spring.jpa.hibernate.ddl-auto=create-drop` et `jdbc:h2:mem:mesnotes`, les tables sont recréées à vide à chaque démarrage puis `data.sql` réinsère les données initiales.
* **Mise à jour via `PATCH` sans `save` :** sous `@Transactional`, l'entité chargée est *managed* dans le contexte de persistance ; la modification via `setValeur(...)` est détectée par *dirty checking* et synchronisée en base lors du *flush*/commit.
* **Protection contre `3 OR 1=1` :** arrêtée par le typage fort (`Long` via `MethodArgumentTypeMismatchException`) et par les requêtes paramétrées de JPA/JDBC (`:id` / `?`). Si le paramètre était déclaré en `String`, il ne déclencherait pas d'erreur de type à lui seul, mais resterait protégé contre l'injection SQL tant qu'il est passé comme paramètre lié (`:id`) et non concaténé dans la chaîne de requête.
* **N+1 et `JOIN FETCH` :** sans `JOIN FETCH`, charger des notes avec leurs matières peut provoquer 1 requête pour les notes + N requêtes pour les matières (30 notes dans 30 matières différentes peuvent déclencher jusqu'à 31 requêtes `SELECT` si `matiere` est chargée individuellement). Avec `JOIN FETCH n.matiere`, la récupération se fait en une seule requête. `EAGER` charge immédiatement l'association, `LAZY` la charge à la demande ; par défaut `@ManyToOne` est `EAGER` et `@OneToMany` est `LAZY`.
