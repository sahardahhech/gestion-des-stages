# Mini-projet Spring Boot : Gestion des stages et du suivi des étudiants

Tu es mon assistant de développement pour un mini-projet universitaire réalisé à trois. Réponds en français. Construis l'application étape par étape, **avec la méthode vue dans mon cours** (décrite en section 3), même si tu connais une approche plus moderne. Explique brièvement chaque étape : je dois pouvoir présenter et défendre le code.

## 1. Déroulement imposé

1. Regarde d'abord ce qui existe dans le dossier ouvert. N'écrase rien.
2. Crée `.kiro/steering/regles-projet.md` (`inclusion: always`) avec les sections 2, 3 et 4 ci-dessous.
3. Crée une spec `gestion-stages` : `requirements.md`, puis `design.md`, puis `tasks.md`. **Arrête-toi après chaque fichier et attends ma validation.**
4. Réalise ensuite les tâches **une par une**. Après chaque tâche : lance `mvn test`, corrige les erreurs, puis donne-moi la liste des fichiers modifiés, ce que je dois vérifier dans Eclipse, et un message de commit proposé. Attends mon accord avant la tâche suivante.
5. Ne fais ni commit, ni push, ni fusion sans que je le demande.
6. Si le sujet est ambigu, choisis la solution la plus simple et note-la dans `docs/hypotheses.md`. N'ajoute aucune fonctionnalité hors sujet.

## 2. Environnement : Eclipse, pas VS Code

- Je développe, lance et débogue dans **Eclipse avec Spring Tools**, sous Windows. Toi, tu modifies seulement les fichiers du même dossier.
- Projet **Maven standard**, à la racine du dossier ouvert, importable par `File > Import > Maven > Existing Maven Projects`.
- Ne crée pas de dossier `.vscode`, ne propose ni extension ni manipulation VS Code. Toutes tes instructions d'interface concernent Eclipse.
- Ne crée pas et ne modifie pas `.project`, `.classpath` et `.settings/` : Eclipse les génère. Mets-les dans `.gitignore`, avec `target/`, `bin/` et `.env`.
- Après une modification de fichiers, rappelle-moi : `F5` (Refresh) sur le projet. Après une modification du `pom.xml` : `Maven > Update Project` (`Alt+F5`).
- Je lance l'application moi-même par `Run As > Spring Boot App`. Ne laisse jamais un serveur tourner : il bloquerait le port 8080. Utilise `mvn test`, pas `mvn clean`, pour ne pas gêner la compilation d'Eclipse.
- MySQL vient de **XAMPP** (port 3306, utilisateur `root`, mot de passe vide). Je teste l'API avec **ARC** (Advanced REST Client).

## 3. Méthode du cours à respecter

### Versions et dépendances
- Java 21, Maven, packaging `jar`, `spring-boot-starter-parent` **3.5.16** (même génération 3.5 que dans le cours). Ne passe pas à Spring Boot 4.
- groupId `spring.stages`, artifactId `gestion-stages`, package racine `spring.stages`.
- Dépendances : web, data-jpa, thymeleaf, validation, security, devtools, `thymeleaf-layout-dialect` (`nz.net.ultraq.thymeleaf`), `mysql-connector-j`. Pour les tests : `spring-boot-starter-test`, `spring-security-test`, `h2`. Laisse Spring Boot gérer leurs versions.
- **Pas de Lombok, pas de MapStruct** : constructeurs, getters, setters et `toString()` écrits à la main, comme dans le cours.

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

Règle de couches : contrôleur → métier → repository. Aucun contrôleur n'appelle un repository. La conversion entité/DTO et les transactions sont dans la couche métier.

### Conventions de code
- Injection par `@Autowired` sur les attributs. Commentaires courts en français.
- JPA : annotations `jakarta.persistence`, `@Id @GeneratedValue private Long id`, `@Column(length = ...)`, relations bidirectionnelles avec `mappedBy`, `Collection<...>` initialisée par `new ArrayList<>()`, cascades choisies et justifiées. Pas de relation dans les `toString()`.
- Héritage JPA : classe abstraite `Personne` avec `@Inheritance(strategy = InheritanceType.JOINED)`, `@DiscriminatorColumn(name = "TYPE_PERSONNE")` et `@DiscriminatorValue` dans les sous-classes.
- Repositories : méthodes requêtes (`findByNomContainingIgnoreCase`, etc.), et `@Query` avec `@Param` seulement si nécessaire, par exemple pour les statistiques.
- Contrôleurs SSR : actions `/index`, `/form`, `/save`, `/edit`, `/update`, `/delete`. Objet `Model`, pagination avec `PageRequest.of(p, 6)`, attributs `pages`, `pageCourante` et `motCle`, conservés d'une page à l'autre.
- Validation : `@NotNull`, `@Size`, `@Email`, etc. (`jakarta.validation`), `@Valid` + `BindingResult`, retour au formulaire en cas d'erreur, puis page `confirmation` ou redirection.
- Vues Thymeleaf : un `layout.html` commun (menu selon le rôle, pied de page, déconnexion), `layout:decorate="~{layout}"`, `layout:fragment="content"`, `th:each`, `th:object`, `th:field`, `th:errors`, listes `select`.
- Style : **Bootstrap 3** (classes `panel`, `navbar-default`, `table-striped`) dans `static/css/bootstrap.min.css`, et `static/css/mon_style.css`. Si `bootstrap.min.css` est absent, demande-moi de copier celui fourni en cours. N'écris pas de faux fichier à sa place.
- REST : `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestBody`, format JSON.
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

Les tests utilisent H2, avec leur propre `src/test/resources/application.properties` (sans le dialecte MySQL).

### Sécurité (approche stateful du cours)
- Entités `User` (table `users` : `username`, `password`, `actived`) et `Role`, liées par `@ManyToMany` et la table `USERS_ROLES`. Rôles : `ADMIN`, `ENSEIGNANT`, `ETUDIANT`.
- `SecurityConfig` avec `jdbcAuthentication()`, page `/login` personnalisée, redirection vers `/accueil`, déconnexion, et `@Secured` activé par `@EnableMethodSecurity(securedEnabled = true)`.
- La même session sert aux pages SSR et à l'interface CSR. **Pas de JWT.**

### Adaptations nécessaires du cours
Applique ces corrections et liste-les dans `docs/hypotheses.md` :
- Garde `mysql-connector-j` ; n'utilise pas `mysql-connector-java` 5.1.6, incompatible avec cette version.
- Remplace la syntaxe dépréciée `.and()`, `authorizeRequests()` et `@EnableGlobalMethodSecurity` par les lambdas, `authorizeHttpRequests` et `@EnableMethodSecurity`.
- Utilise `BCryptPasswordEncoder` au lieu de `NoOpPasswordEncoder`. Le `@Bean` doit être une méthode **`static`** dans `SecurityConfig`, sinon l'injection dans `globalConfig` crée une dépendance circulaire.
- La requête des utilisateurs doit lire la colonne `actived`, pour qu'un compte désactivé ne puisse pas se connecter.
- Garde la protection CSRF. `th:action` ajoute le jeton aux formulaires ; pour le CSR, expose `GET /api/csrf`, qui retourne le `CsrfToken`, et envoie-le dans l'en-tête `X-CSRF-TOKEN`.
- Suppression et déconnexion par formulaire `POST` avec confirmation, jamais par un lien `GET`. En REST, utilise `DELETE /{id}`.
- Une requête non authentifiée vers `/api/**` reçoit une réponse 401, pas une redirection vers `/login`.
- Utilise `LocalDate` et `LocalDateTime` avec `@DateTimeFormat` au lieu de `java.util.Date`.

## 4. Sujet

L'application permet à un établissement universitaire de gérer les étudiants en stage, les entreprises d'accueil, les enseignants encadrants et les étapes du suivi des stages.

### Fonctionnalités par acteur
**Administrateur pédagogique (`ADMIN`)**
- Gérer les étudiants et les enseignants (avec leur compte de connexion).
- Gérer les entreprises d'accueil.
- Affecter un enseignant à un étudiant.
- Créer les stages, les consulter et voir leurs statistiques (par statut, par entreprise, par enseignant).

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

**Contrôle d'accès aux données :** un enseignant n'accède qu'aux stages de ses étudiants, et un étudiant qu'à son propre stage. Vérifie-le dans la couche métier à partir de l'utilisateur connecté, pas seulement en masquant des liens.

### Modèle de départ (à affiner dans `design.md`)
- `Personne` (nom, prénom, email, `@OneToOne` vers `User`) ; sous-classes `Etudiant` (numéro d'inscription, filière, niveau, `@ManyToOne` vers son encadrant) et `Enseignant` (spécialité, grade).
- `Entreprise` (raison sociale, secteur, adresse, email, téléphone), avec plusieurs stages.
- `Stage` (sujet, description, dates, statut `EN_ATTENTE`, `EN_COURS` ou `TERMINE`), `@OneToOne` avec `Etudiant`, `@ManyToOne` vers `Entreprise`. Hypothèse : un seul stage par étudiant. La date de fin doit suivre la date de début.
- Rattachés à un stage : `Etape` (libellé, ordre, échéance, statut, date de validation), `Reunion` (date, lieu, ordre du jour, compte rendu), `Observation` (type `OBSERVATION` ou `RECOMMANDATION`, contenu, date), `Avancement` (date, description, pourcentage de 0 à 100), `Livrable` (titre, description, lien, date de dépôt).

### Répartition SSR / CSR
- **SSR (Thymeleaf)** : toutes les fonctionnalités des trois acteurs.
- **CSR** : une interface en HTML, CSS et JavaScript simple avec `fetch`, sans framework, dans `src/main/resources/static/csr/`. Elle couvre l'espace étudiant (stage, avancement, livrables, observations) et les statistiques de l'administrateur. Affiche les données avec `textContent`, jamais `innerHTML`.
- **API REST** sous `/api/...` : opérations CRUD des étudiants, enseignants, entreprises et stages, plus les opérations du suivi et les statistiques. Elle échange des **DTO**, jamais des entités, et n'expose jamais un mot de passe. Codes HTTP corrects (200, 201, 204, 400, 401, 403, 404, 409).
- **Erreurs** : JSON homogène pour l'API et page d'erreur Thymeleaf pour le SSR.

## 5. Travail à trois avec GitHub

Marque chaque tâche de `tasks.md` avec son responsable et sa branche :
- **Étudiant 1, `feature/ssr-...`** : pages Thymeleaf, contrôleurs MVC, formulaires, navigation.
- **Étudiant 2, `feature/rest-csr-...`** : contrôleurs REST, DTO, interface CSR, appels HTTP.
- **Étudiant 3, `feature/metier-...`** : entités, relations, repositories, services, Docker, tests de persistance.

Prévois une branche `main` stable et une branche `develop`, avec une Pull Request par fonctionnalité relue par un autre membre. Définis tôt les interfaces `IXxxMetier` et les DTO, pour que les trois puissent avancer en parallèle.

## 6. Ordre des tâches

1. Projet Maven, configuration, démarrage dans Eclipse.
2. Entités, relations et repositories, avec tests `@DataJpaTest`.
3. Interfaces et services métier, exceptions, données de démonstration.
4. Sécurité : utilisateurs, rôles, page de connexion.
5. SSR : layout, puis espaces administrateur, enseignant et étudiant.
6. DTO, API REST et gestion des erreurs.
7. Interface CSR.
8. Tests des services et tests `MockMvc` des droits d'accès, dont un étudiant qui tente de lire le stage d'un autre.
9. Docker : `Dockerfile` en plusieurs étapes avec Java 21, et `docker-compose.yml` avec l'application et MySQL 8.4, volume de données, `healthcheck`, identifiants dans `.env` avec un `.env.example`. Publie MySQL sur le port **3307** de ma machine, car XAMPP occupe 3306.
10. `README.md` (installation avec Eclipse et XAMPP, puis avec Docker, comptes de démonstration, requêtes ARC) et documents pour le rapport.

## 7. Documents pour le rapport

Dans `docs/`, à partir du code réellement écrit :
- Diagrammes **PlantUML** : paquetages, classes par couche, déploiement, une séquence SSR et une séquence CSR. Pour chacun, un commentaire expliquant ce qu'il représente et pourquoi cette conception a été retenue.
- `docs/notes-rapport.md`, selon le plan demandé : introduction et cahier des charges, architecture logicielle, conception UML, réalisation technique (dont la liste des endpoints), collaboration et intégration, tests et déploiement.
- N'invente ni résultat de test, ni capture, ni historique GitHub. Indique `À COMPLÉTER` quand l'information doit venir de nous. Le rapport final (15 à 20 pages) sera rédigé par l'équipe.

## 8. Terminé quand

- `mvn test` réussit et l'application démarre depuis Eclipse avec XAMPP.
- Chaque fonctionnalité de la section 4 fonctionne avec le bon rôle et est refusée aux autres.
- `docker compose up --build` démarre l'application et sa base.
- Les diagrammes correspondent au code.

Commence maintenant par les points 1 à 3 de la section 1, et arrête-toi après `requirements.md`.
