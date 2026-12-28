---
inclusion: always
---

# Règles du projet : gestion des stages et du suivi des étudiants

Assistant de développement pour un mini-projet universitaire **en binôme**.
Répondre en français. Construire l'application étape par étape, **avec la méthode
vue dans le cours** décrite ci-dessous, même si une approche plus moderne existe.
Expliquer brièvement chaque étape : le code doit pouvoir être présenté et défendu.

## Environnement : Eclipse, pas VS Code

- Le développeur lance et débogue dans **Eclipse avec Spring Tools**, sous Windows.
  L'assistant modifie seulement les fichiers du dossier ouvert.
- Projet **Maven standard** à la racine du dossier, importable par
  `File > Import > Maven > Existing Maven Projects`.
- Ne pas créer de dossier `.vscode`, ne pas proposer d'extension ou de manipulation
  VS Code. Toutes les instructions d'interface concernent Eclipse.
- Ne pas créer ni modifier `.project`, `.classpath` et `.settings/` : Eclipse les
  génère. Les mettre dans `.gitignore`, avec `target/`, `bin/` et `.env`.
- Après une modification de fichiers : rappeler `F5` (Refresh) sur le projet.
  Après une modification du `pom.xml` : `Maven > Update Project` (`Alt+F5`).
- L'application est lancée par le développeur via `Run As > Spring Boot App`.
  Ne jamais laisser de serveur lancé (port 8080 bloqué). Utiliser `mvn test`,
  pas `mvn clean`, pour ne pas gêner la compilation d'Eclipse.
- MySQL vient de **XAMPP** (port 3306, utilisateur `root`, mot de passe vide).
  L'API est testée avec **ARC** (Advanced REST Client).

## Méthode du cours à respecter

### Versions et dépendances
- Java 21, Maven, packaging `jar`, `spring-boot-starter-parent` **3.5.16**
  (même génération 3.5 que le cours). Ne pas passer à Spring Boot 4.
- groupId `spring.stages`, artifactId `gestion-stages`, package racine `spring.stages`.
- Dépendances : web, data-jpa, thymeleaf, validation, security, devtools,
  `thymeleaf-layout-dialect` (`nz.net.ultraq.thymeleaf`), `mysql-connector-j`.
  Pour les tests : `spring-boot-starter-test`, `spring-security-test`, `h2`.
  Spring Boot gère leurs versions.
- **Pas de Lombok, pas de MapStruct** : constructeurs, getters, setters et
  `toString()` écrits à la main.

### Packages
| Package | Contenu |
|---|---|
| `spring.stages` | classe de démarrage, `SecurityConfig`, `WebMVCConfig` |
| `spring.stages.model` | entités JPA et enums |
| `spring.stages.repository` | interfaces `XxxRepository extends JpaRepository<Xxx, Long>` |
| `spring.stages.metier` | interfaces `IXxxMetier` et implémentations `XxxMetierImpl` annotées `@Service` |
| `spring.stages.dto` | DTO de l'API REST |
| `spring.stages.controller` | `XxxController` (`@Controller`, SSR) et `XxxRESTController` (`@RestController`, API) |
| `spring.stages.exception` | exceptions métier et gestion globale des erreurs |

Règle de couches : contrôleur → métier → repository. Aucun contrôleur n'appelle
un repository. La conversion entité/DTO et les transactions sont dans la couche métier.

### Conventions de code
- Injection par `@Autowired` sur les attributs. Commentaires courts en français.
- JPA : annotations `jakarta.persistence`, `@Id @GeneratedValue private Long id`,
  `@Column(length = ...)`, relations bidirectionnelles avec `mappedBy`,
  `Collection<...>` initialisée par `new ArrayList<>()`, cascades choisies et
  justifiées. Pas de relation dans les `toString()`.
- Héritage JPA : classe abstraite `Personne` avec
  `@Inheritance(strategy = InheritanceType.JOINED)`,
  `@DiscriminatorColumn(name = "TYPE_PERSONNE")` et `@DiscriminatorValue`
  dans les sous-classes.
- Repositories : méthodes requêtes (`findByNomContainingIgnoreCase`, etc.), et
  `@Query` avec `@Param` seulement si nécessaire, par exemple pour les statistiques.
- Contrôleurs SSR : actions `/index`, `/form`, `/save`, `/edit`, `/update`,
  `/delete`. Objet `Model`, pagination avec `PageRequest.of(p, 6)`, attributs
  `pages`, `pageCourante` et `motCle`, conservés d'une page à l'autre.
- Validation : `@NotNull`, `@Size`, `@Email`, etc. (`jakarta.validation`),
  `@Valid` + `BindingResult`, retour au formulaire en cas d'erreur, puis page
  `confirmation` ou redirection.
- Vues Thymeleaf : un `layout.html` commun (menu selon le rôle, pied de page,
  déconnexion), `layout:decorate="~{layout}"`, `layout:fragment="content"`,
  `th:each`, `th:object`, `th:field`, `th:errors`, listes `select`.
- Style : **Bootstrap 3** (classes `panel`, `navbar-default`, `table-striped`)
  dans `static/css/bootstrap.min.css`, et `static/css/mon_style.css`. Si
  `bootstrap.min.css` est absent, demander de copier celui fourni en cours.
  Ne pas écrire de faux fichier à sa place.
- REST : `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`,
  `@PathVariable`, `@RequestBody`, format JSON.
- Données de démonstration insérées au démarrage, uniquement si la base est vide.

### Configuration
Dans `application.properties`, pour fonctionner avec XAMPP comme avec Docker :

```properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/gestion_stages?createDatabaseIfNotExist=true}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

Les tests utilisent H2, avec leur propre `src/test/resources/application.properties`
(sans le dialecte MySQL).

### Sécurité (approche stateful du cours)
- Entités `User` (table `users` : `username`, `password`, `actived`) et `Role`,
  liées par `@ManyToMany` et la table `USERS_ROLES`. Rôles : `ADMIN`,
  `ENSEIGNANT`, `ETUDIANT`.
- `SecurityConfig` avec `jdbcAuthentication()`, page `/login` personnalisée,
  redirection vers `/accueil`, déconnexion, et `@Secured` activé par
  `@EnableMethodSecurity(securedEnabled = true)`.
- La même session sert aux pages SSR et à l'interface CSR. **Pas de JWT.**

### Adaptations nécessaires du cours
À appliquer et à lister dans `docs/hypotheses.md` :
- Garder `mysql-connector-j` ; ne pas utiliser `mysql-connector-java` 5.1.6,
  incompatible avec cette version.
- Remplacer la syntaxe dépréciée `.and()`, `authorizeRequests()` et
  `@EnableGlobalMethodSecurity` par les lambdas, `authorizeHttpRequests` et
  `@EnableMethodSecurity`.
- Utiliser `BCryptPasswordEncoder` au lieu de `NoOpPasswordEncoder`. Le `@Bean`
  doit être une méthode **`static`** dans `SecurityConfig`, sinon l'injection dans
  `globalConfig` crée une dépendance circulaire.
- La requête des utilisateurs doit lire la colonne `actived`, pour qu'un compte
  désactivé ne puisse pas se connecter.
- Garder la protection CSRF. `th:action` ajoute le jeton aux formulaires ; pour
  le CSR, exposer `GET /api/csrf`, qui retourne le `CsrfToken`, et l'envoyer dans
  l'en-tête `X-CSRF-TOKEN`.
- Suppression et déconnexion par formulaire `POST` avec confirmation, jamais par
  un lien `GET`. En REST, utiliser `DELETE /{id}`.
- Une requête non authentifiée vers `/api/**` reçoit une réponse 401, pas une
  redirection vers `/login`.
- Utiliser `LocalDate` et `LocalDateTime` avec `@DateTimeFormat` au lieu de
  `java.util.Date`.

## Sujet

L'application permet à un établissement universitaire de gérer les étudiants en
stage, les entreprises d'accueil, les enseignants encadrants et les étapes du
suivi des stages.

### Fonctionnalités par acteur
**Administrateur pédagogique (`ADMIN`)**
- Gérer les étudiants et les enseignants (avec leur compte de connexion).
- Gérer les entreprises d'accueil.
- Affecter un enseignant à un étudiant.
- Créer les stages, les consulter et voir leurs statistiques (par statut, par
  entreprise, par enseignant).

**Enseignant encadrant (`ENSEIGNANT`)**
- Consulter les étudiants qui lui sont affectés.
- Gérer les réunions de suivi.
- Ajouter des observations et des recommandations.
- Valider les étapes de progression du stage.

**Étudiant stagiaire (`ETUDIANT`)**
- Consulter les informations de son stage.
- Déclarer l'avancement de ses travaux.
- Déposer les informations ou les liens vers ses livrables (pas d'envoi de fichier).
- Consulter les observations de son encadrant.

**Contrôle d'accès aux données :** un enseignant n'accède qu'aux stages de ses
étudiants, et un étudiant qu'à son propre stage. Le vérifier dans la couche métier
à partir de l'utilisateur connecté, pas seulement en masquant des liens.

### Modèle de départ (affiné dans `design.md`)
- `Personne` (nom, prénom, email, `@OneToOne` vers `User`) ; sous-classes
  `Etudiant` (numéro d'inscription, filière, niveau, `@ManyToOne` vers son
  encadrant) et `Enseignant` (spécialité, grade).
- `Entreprise` (raison sociale, secteur, adresse, email, téléphone), avec
  plusieurs stages.
- `Stage` (sujet, description, dates, statut `EN_ATTENTE`, `EN_COURS` ou
  `TERMINE`), `@OneToOne` avec `Etudiant`, `@ManyToOne` vers `Entreprise`.
  Hypothèse : un seul stage par étudiant. La date de fin doit suivre la date de
  début.
- Rattachés à un stage : `Etape` (libellé, ordre, échéance, statut, date de
  validation), `Reunion` (date, lieu, ordre du jour, compte rendu),
  `Observation` (type `OBSERVATION` ou `RECOMMANDATION`, contenu, date),
  `Avancement` (date, description, pourcentage de 0 à 100), `Livrable`
  (titre, description, lien, date de dépôt).

### Répartition SSR / CSR
- **SSR (Thymeleaf)** : toutes les fonctionnalités des trois acteurs.
- **CSR** : une interface en HTML, CSS et JavaScript simple avec `fetch`, sans
  framework, dans `src/main/resources/static/csr/`. Elle couvre l'espace étudiant
  (stage, avancement, livrables, observations) et les statistiques de
  l'administrateur. Afficher les données avec `textContent`, jamais `innerHTML`.
- **API REST** sous `/api/...` : opérations CRUD des étudiants, enseignants,
  entreprises et stages, plus les opérations du suivi et les statistiques. Elle
  échange des **DTO**, jamais des entités, et n'expose jamais un mot de passe.
  Codes HTTP corrects (200, 201, 204, 400, 401, 403, 404, 409).
- **Erreurs** : JSON homogène pour l'API et page d'erreur Thymeleaf pour le SSR.
