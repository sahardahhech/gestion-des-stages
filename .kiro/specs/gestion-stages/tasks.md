# Tasks — gestion des stages et du suivi des étudiants

Projet **en binôme** (répartition réelle du travail : À COMPLÉTER dans le
rapport). Déroulement : une tâche à la fois, `mvn test` après chaque tâche,
validation, puis Pull Request relue et fusionnée par l'utilisatrice.
Chaque tâche = une branche courte = une Pull Request vers `main`.

Après chaque tâche : `F5` sur le projet dans Eclipse ; après toute modification
du `pom.xml` : `Maven > Update Project` (`Alt+F5`) ; démarrage uniquement par
`Run As > Spring Boot App` (puis arrêter l'application avant de continuer).

## Tâches

Les cases cochées indiquent que le code est écrit. Les branches, commits et Pull
Requests restent à faire par l'équipe.

- [x] T1 — Socle Maven et configuration. Branche `feature/projet-initial`.
  Créer `pom.xml` (parent 3.5.16, Java 21, jar, dépendances du cours sans
  Lombok ni MapStruct), classe `GestionStagesApplication`,
  `application.properties` MySQL/XAMPP, `.gitignore`, squelettes de paquetages.
  Vérifier dans Eclipse : import `Existing Maven Projects`, `Alt+F5`,
  démarrage sans erreur, base `gestion_stages` créée par XAMPP MySQL.

- [x] T2 — Entités, relations, repositories. Branche `feature/modele-donnees`.
  Enums, `Personne`/`Etudiant`/`Enseignant` (JOINED + discriminateur), `User`,
  `Role`, `Entreprise`, `Stage` et les cinq entités de suivi ; repositories
  avec méthodes requêtes utiles (recherche, existence, compteurs de stats).
  Tests `@DataJpaTest` H2. Vérifier : `mvn test` vert, tables visibles dans
  phpMyAdmin après un démarrage.

- [x] T3 — Métier, exceptions, données de démonstration. Branche
  `feature/metier`. Interfaces `IXxxMetier` et implémentations `@Service`
  transactionnelles, conversions entité/DTO, exceptions métier, contrôle
  d'accès par rôle et par propriété, insertion des données de démo si la
  base est vide. Vérifier : `mvn test` vert, données présentes après
  redémarrage une seule fois.

- [x] T4 — Sécurité. Branche `feature/securite`. `SecurityConfig`
  (`jdbcAuthentication` filtrant `actived`, BCrypt en méthode `static`,
  `authorizeHttpRequests`, 401 JSON sur `/api/**`), page `/login`, `/accueil`,
  `@EnableMethodSecurity` + `@Secured`. Vérifier dans Eclipse : connexion des
  trois comptes de démo, compte désactivé refusé, redirections correctes.

- [x] T5 — SSR : layout et espace ADMIN. Branche `feature/ssr-admin`.
  `layout.html`, `erreur.html`, `confirmation.html`, contrôleurs et vues des
  étudiants (avec affectation d'un enseignant), enseignants, entreprises,
  stages et statistiques ; pagination, recherche, validation `@Valid` +
  `BindingResult`, suppression par `POST` avec confirmation. Vérifier : chaque
  CRUD au clavier, pages conservées, erreurs de saisie affichées.

- [x] T6 — SSR : espaces ENSEIGNANT et ETUDIANT. Branche
  `feature/ssr-suivi`. Mes étudiants, réunions, observations et
  recommandations, validation des étapes côté enseignant ; stage, avancements,
  livrables et observations reçues côté étudiant. Vérifier : un enseignant ne
  voit que ses étudiants, un étudiant que son stage (page d'erreur sinon).

- [x] T7 — DTO, API REST et gestion des erreurs. Branche
  `feature/rest-api`. DTO sans mot de passe, contrôleurs REST CRUD (étudiants,
  enseignants, entreprises, stages), suivi et statistiques, `GET /api/csrf`,
  gestion globale des erreurs JSON et codes HTTP 200/201/204/400/401/403/404/409.
  Vérifier dans ARC : CRUD complet, 401 anonyme, 403 sur les données d'autrui,
  réponse CSRF.

- [x] T8 — Interface CSR. Branche `feature/csr`. Pages statiques sous
  `static/csr/` : espace étudiant (stage, avancements, livrables,
  observations) et statistiques admin, `fetch` natif, affichage par
  `textContent`, envoi de `X-CSRF-TOKEN`. Vérifier dans le navigateur : données
  affichées connecté, requêtes refusées déconnecté.

- [x] T9 — Tests services et MockMvc des droits. Branche `feature/tests`.
  Tests des règles métier (unicité d'un stage, dates, pourcentage, accès) et
  tests MockMvc/spring-security-test des rôles, dont un étudiant qui tente de
  lire le stage d'un autre (403 attendu) et `/api/**` anonyme (401 attendu).
  Vérifier : `mvn test` entièrement vert.

- [x] T10 — Docker. Branche `feature/docker`. `Dockerfile` multi-étapes
  Java 21, `docker-compose.yml` avec MySQL 8.4 publié sur **3307**, volume de
  données, healthcheck, `.env` et `.env.example`. Vérifier :
  `docker compose up --build` puis arrêt propre.

- [x] T11 — README et documents du rapport. Branche `feature/docs`.
  `README.md` (installation Eclipse/XAMPP puis Docker, comptes de démonstration,
  requêtes ARC), diagrammes PlantUML dans `docs/` mis en cohérence avec le
  code, `docs/notes-rapport.md` avec les « À COMPLÉTER » (dont la répartition
  réelle du travail). Vérifier : chaque section relatable face au code.

## Marquage binôme

Tâches pouvant être menées en parallèle par un second membre du binôme, sans
que les autres tâches en dépendent : **T8 (CSR)**, **T10 (Docker)** et
**T11 (README/documents)**. Elles ne commencent qu'après T7 pour T8, et après
T9 pour T10 et T11.
