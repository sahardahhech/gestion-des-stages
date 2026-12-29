# Hypothèses et décisions d'équipe

Décisions prises pour lever les ambiguïtés du sujet. Chaque hypothèse est
suffisamment simple à présenter et à justifier dans le rapport.

## Hypothèses

- **H-1 — Un seul stage par étudiant.** Le sujet ne l'impose pas : c'est un
  choix de l'équipe pour simplifier le modèle. Conséquences : relation
  `@OneToOne` entre `Stage` et `Etudiant`, refus de la création d'un second
  stage pour un étudiant déjà en stage (message SSR, code 409 côté API).
- **H-2 — Mot de passe vide en modification.** Dans les formulaires de
  modification d'un étudiant ou d'un enseignant, laisser le champ mot de passe
  vide conserve le mot de passe existant. Saisir une valeur le remplace
  (réencodé en BCrypt).
- **H-3 — Personnes sans stage ni affectation.** Un étudiant sans stage et un
  enseignant sans étudiant voient un message « aucune donnée » dans leur
  espace, sans erreur : les entités sont créées sans leurs éléments de suivi.
- **H-4 — Responsable de stage.** Un stage est relié à l'étudiant et à
  l'entreprise seulement ; l'encadrant est celui affecté à l'étudiant. Le
  contrôle d'accès enseignant s'appuie donc sur cette affectation.
- **H-5 — Contrôleurs SSR et DTO.** Conformément au cours, les contrôleurs
  Thymeleaf valident directement les **entités** avec `@Valid` +
  `BindingResult` ; seuls les contrôleurs REST échangent des **DTO**, produits
  dans la couche métier.
- **H-6 — Collaboration officielle.** Le projet est présenté comme un projet
  **en binôme** ; la répartition réelle du travail est laissée à
  « À COMPLÉTER » dans les documents du rapport. Le Git suit un flux simple :
  branche `main` stable, une branche courte par fonctionnalité, une Pull
  Request relue et fusionnée par l'utilisatrice elle-même.

- **H-7 — Étapes créées automatiquement.** Le sujet dit que l'enseignant valide
  les étapes, sans dire qui les crée. Chaque nouveau stage reçoit donc cinq
  étapes par défaut, dont les échéances sont réparties entre le début et la fin.
  Si les dates du stage changent, les étapes non validées sont réparties à nouveau.
- **H-8 — Suppressions refusées.** Une entreprise qui a des stages et un
  enseignant qui encadre des étudiants ne peuvent pas être supprimés (message
  clair en SSR, code 409 en REST). Supprimer un étudiant supprime son compte,
  son stage et le suivi.
- **H-9 — Étudiant d'un stage.** Il est choisi à la création et ne change plus :
  le suivi enregistré lui appartient.
- **H-10 — Nom d'utilisateur.** C'est la clé du compte, comme dans le cours. Il
  ne peut pas être modifié après la création.
- **H-11 — Messagerie.** Elle n'est pas demandée par le sujet : c'est un ajout
  de l'équipe. Il y a une conversation par stage, entre l'étudiant et son
  encadrant : l'administrateur ne la lit pas. Chaque étudiant et chaque
  enseignant a aussi une conversation avec l'administration, commune à tous
  les administrateurs.
- **H-12 — Notifications.** Elles s'affichent dans l'application (cloche),
  sans email. Chaque utilisateur ne voit que les siennes.
  L'administrateur peut en envoyer à tous ; l'enseignant à ses étudiants et à
  l'administration ; l'étudiant à son encadrant et à l'administration.
- **H-13 — Filtre des étudiants.** La « spécialité » d'un étudiant est sa
  filière. Le sujet et la société sont ceux de son stage.
- **H-14 — React.** Il sert pour l'espace enseignant et l'espace administrateur.
  L'espace étudiant reste en JavaScript simple, comme dans le cours.
- **H-15 — Calendrier.** L'administrateur et l'enseignant voient les stages en
  cours ; l'étudiant voit les dates de son propre stage.
- **H-16 — Pourcentage calculé.** L'étudiant décrit son travail, mais ne choisit
  pas de pourcentage : c'est la part des étapes validées par l'encadrant. Avec
  cinq étapes, chacune vaut 20 %.

## Adaptations du cours (listées aussi dans le steering)

- `mysql-connector-j` conservé ; `mysql-connector-java` 5.1.6 écarté
  (incompatible Java 21 / Boot 3.5).
- Sécurité modernisée : lambdas et `authorizeHttpRequests` à la place de
  `.and()` / `authorizeRequests()` ; `@EnableMethodSecurity` à la place de
  `@EnableGlobalMethodSecurity`.
- `BCryptPasswordEncoder` au lieu de `NoOpPasswordEncoder` ; le bean est une
  méthode `static` dans `SecurityConfig` pour éviter la dépendance circulaire.
- La requête JDBC des utilisateurs filtre sur `actived` (un compte désactivé
  ne peut pas se connecter).
- CSRF conservé : jeton dans les formulaires Thymeleaf (`th:action`) et
  endpoint `GET /api/csrf` pour l'interface CSR (en-tête `X-CSRF-TOKEN`).
- Suppression et déconnexion par `POST` avec confirmation ; `DELETE /{id}` en REST.
- `/api/**` non authentifié répond 401 en JSON, sans redirection vers `/login`.
- `LocalDate` / `LocalDateTime` avec `@DateTimeFormat` au lieu de `java.util.Date`.
- Requêtes de connexion du cours conservées (`user_username`, `roles_role`) :
  `username` et `role` sont les clés primaires de `User` et `Role`.
- `@Secured("ROLE_...")` comme dans le cours, car le préfixe `ROLE_` est ajouté
  à la lecture des rôles.
- `@JdbcTypeCode(SqlTypes.VARCHAR)` sur les enums : sans cela, Hibernate 6 crée
  une colonne `ENUM` dans MySQL, difficile à faire évoluer.
- `thymeleaf-extras-springsecurity6` ajouté pour afficher le menu selon le rôle
  (`sec:authorize`).
- `@InitBinder` limite les champs acceptés par chaque formulaire, car les
  contrôleurs reçoivent directement des entités.
- Les rôles sont vérifiés sur l'URL (`requestMatchers`) en plus de `@Secured`.
- Le thème `mon_style.css` complète Bootstrap 3, sans changer la méthode du cours.
- `bootstrap.min.css` est le fichier officiel de Bootstrap 3.4.1. Il peut être
  remplacé par celui fourni en cours.
