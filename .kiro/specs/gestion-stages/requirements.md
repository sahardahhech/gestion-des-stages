# Requirements — gestion des stages et du suivi des étudiants

## 1. Objectif et contexte

Application web Spring Boot destinée à un établissement universitaire pour gérer
les stages des étudiants : entreprises d'accueil, enseignants encadrants, suivi
de la progression (étapes, réunions, observations, avancements, livrables).
C'est un mini-projet universitaire **en binôme**, mené
avec la méthode du cours :
Maven, Spring MVC/Thymeleaf (SSR), Spring Data JPA, MySQL (XAMPP ou Docker),
Spring Security stateful, et une API REST consommée par une petite interface CSR.

## 2. Acteurs et intérêts

- **Administrateur pédagogique (rôle `ADMIN`)** : gère les personnes, les
  entreprises, les stages et consulte les statistiques.
- **Enseignant encadrant (rôle `ENSEIGNANT`)** : suit les étudiants qui lui sont
  affectés et pilote la progression de leurs stages.
- **Étudiant stagiaire (rôle `ETUDIANT`)** : consulte son stage et déclare son
  avancement et ses livrables.

Chaque personne physique possède un compte de connexion lié à son rôle.

## 3. User stories et scénarios

### ADMIN — gestion des étudiants

**US-01 : lister, rechercher et paginer les étudiants**
- Scénario : l'administrateur ouvre `/etudiants/index`.
  - QUAND il saisit un mot-clé ALORS la liste est filtrée sur le nom,
    sans tenir compte de la casse.
  - QUAND il navigue entre les pages ALORS le mot-clé et la page courante
    sont conservés, et chaque page affiche 6 étudiants.

**US-02 : créer un étudiant avec son compte**
- Scénario : l'administrateur ouvre `/etudiants/form` puis valide.
  - QUAND le nom, le prénom, l'email, le numéro d'inscription ou le mot de
    passe manque ou est trop court ALORS le formulaire revient avec les
    messages d'erreur et les saisies déjà saisies.
  - QUAND un username déjà utilisé est saisi ALORS la création est refusée
    avec une erreur explicite.
  - QUAND la saisie est valide ALORS l'étudiant et son compte `ETUDIANT`
    sont créés et un message de confirmation s'affiche.

**US-03 : modifier un étudiant**
- Scénario : l'administrateur ouvre `/etudiants/edit?id=...`.
  - QUAND il change la filière et valide ALORS la modification est enregistrée.
  - QUAND il laisse le mot de passe vide ALORS le mot de passe existant est
    conservé.

**US-04 : supprimer un étudiant**
- Scénario : sur la liste, l'administrateur demande la suppression.
  - QUAND il confirme dans la boîte de dialogue ALORS l'étudiant, son compte
    et son stage éventuel sont supprimés par `POST /etudiants/delete`.
  - QUAND il annule ALORS rien ne change. La suppression n'est jamais un lien `GET`.

**US-05 : gérer les enseignants**
- Scénarios identiques à US-01 à US-04, appliqués aux enseignants
  (spécialité, grade, compte `ENSEIGNANT`).

**US-06 : désactiver un compte**
- Scénario : l'administrateur désactive le compte d'un étudiant ou d'un enseignant.
  - QUAND le compte est désactivé (`actived = false`) ALORS la connexion est
    refusée à la prochaine tentative.

### ADMIN — entreprises et affectation

**US-07 : gérer les entreprises**
- Scénario : comme US-01 à US-04, appliqué aux entreprises (raison sociale,
  secteur, adresse, email, téléphone).

**US-08 : affecter un enseignant à un étudiant**
- Scénario : sur la fiche ou le formulaire d'un étudiant, l'administrateur
  choisit un enseignant dans une liste déroulante.
  - QUAND il valide ALORS l'étudiant a cet encadrant ; la liste des stages de
    l'enseignant reflète l'affectation.

### ADMIN — stages

**US-09 : créer un stage**
- Scénario : l'administrateur ouvre `/stages/form`.
  - QUAND il sélectionne un étudiant qui a déjà un stage ALORS la création est
    refusée avec une erreur 409 côté API ou un message d'erreur côté SSR
    (hypothèse d'équipe H-1 : un seul stage par étudiant).
  - QUAND la date de fin précède la date de début ALORS la saisie est refusée.
  - QUAND la saisie est valide ALORS le stage est créé au statut `EN_ATTENTE`.

**US-10 : consulter et faire évoluer les stages**
- Scénario : la liste des stages est paginée et filtrable par mot-clé.
  L'administrateur peut changer le statut (`EN_ATTENTE`, `EN_COURS`, `TERMINE`)
  et supprimer un stage par `POST /stages/delete`.

**US-11 : consulter les statistiques**
- Scénario : l'administrateur ouvre la page des statistiques.
  - ALORS il voit le nombre de stages par statut, par entreprise et par
    enseignant, calculés à partir des données réelles.

### ENSEIGNANT — suivi

**US-12 : consulter ses étudiants**
- Scénario : l'enseignant ouvre son espace.
  - ALORS il voit uniquement les étudiants qui lui sont affectés, avec leur
    stage.
  - QUAND il demande le stage d'un étudiant qui ne lui est pas affecté ALORS
    l'accès est refusé (403 côté API, page d'erreur côté SSR), vérifié dans la
    couche métier.

**US-13 : gérer les réunions de suivi**
- Scénario : pour un stage qu'il encadre, l'enseignant crée, modifie ou
  supprime une réunion (date, lieu, ordre du jour, compte rendu) ; les champs
  obligatoires sont contrôlés.

**US-14 : ajouter observations et recommandations**
- Scénario : l'enseignant saisit une observation de type `OBSERVATION` ou
  `RECOMMANDATION` avec son contenu ; elle est datée et visible par l'étudiant.

**US-15 : valider une étape**
- Scénario : pour un stage qu'il encadre, l'enseignant valide une étape.
  - ALORS l'étape passe au statut validé et porte une date de validation.
  - QUAND l'étudiant concerné tente cette action ALORS elle est refusée.

### ETUDIANT — suivi

**US-16 : consulter son stage**
- Scénario : l'étudiant ouvre son espace.
  - ALORS il voit son stage (sujet, entreprise, dates, statut), ses étapes,
    ses réunions et les observations de son encadrant.
  - QUAND il tente d'accéder au stage d'un autre étudiant ALORS l'accès est
    refusé (403 côté API, page d'erreur côté SSR), vérifié dans la couche métier.

**US-17 : déclarer son avancement**
- Scénario : l'étudiant saisit une date, une description et un pourcentage.
  - QUAND le pourcentage est hors de 0 à 100 ALORS la saisie est refusée.
  - QUAND la saisie est valide ALORS l'avancement est ajouté au suivi.

**US-18 : déposer un livrable**
- Scénario : l'étudiant saisit un titre, une description et un lien (URL).
  - ALORS le livrable est daté et visible par son encadrant. Aucun fichier
    n'est téléversé.

### Messagerie et notifications (ajout de l'équipe)

**US-20 : échanger des messages**
- Scénario : l'étudiant et son encadrant ont une conversation par stage.
  - QUAND l'un écrit ALORS l'autre voit le message et un compteur de non lus.
  - QUAND une autre personne demande la conversation ALORS elle reçoit 403,
    même l'administrateur.
- Scénario : une personne et l'administration ont leur propre conversation.
  - QUAND l'administrateur écrit à un étudiant ou à un enseignant ALORS celui-ci
    peut répondre, et les autres reçoivent 403.

**US-21 : être notifié**
- Scénario : un événement du stage concerne l'utilisateur connecté.
  - ALORS la cloche affiche le nombre de notifications non lues.
  - QUAND il ouvre une notification ALORS elle est lue et la page concernée
    s'affiche.
- Scénario : l'utilisateur écrit une notification.
  - QUAND il choisit un destinataire prévu pour son rôle ALORS la notification
    apparaît dans sa cloche. SINON la réponse est 403.

**US-22 : rechercher**
- Scénario : l'utilisateur écrit un mot dans la barre du haut.
  - ALORS les résultats de son périmètre s'affichent, sans tenir compte des
    accents ni des majuscules.
  - QUAND il valide un nom complet ALORS la fiche s'ouvre.

**US-23 : voir les dates importantes**
- Scénario : l'utilisateur ouvre son accueil.
  - ALORS un calendrier montre les débuts, les fins, les étapes et les réunions
    des stages en cours qu'il a le droit de voir.

### Accès non authentifié

**US-19 : connexion et déconnexion**
- Scénario : un visiteur non connecté.
  - QUAND il demande une page protégée ALORS il est redirigé vers `/login`.
  - QUAND ses identifiants sont incorrects ou son compte désactivé ALORS un
    message d'erreur s'affiche.
  - QUAND il se connecte ALORS il est redirigé vers `/accueil`.
  - QUAND il se déconnecte (formulaire `POST`) ALORS la session est fermée.
  - QUAND une requête vers `/api/**` n'est pas authentifiée ALORS la réponse
    est 401 en JSON, sans redirection vers `/login`.

## 4. Contraintes fonctionnelles transverses

- FR-1 : chaque action SSR et API est réservée au bon rôle (`@Secured` ou
  équivalent) ; l'accès aux données d'autrui est rejeté dans la couche métier
  à partir de l'utilisateur connecté.
- FR-2 : l'API REST sous `/api/...` couvre le CRUD des étudiants, enseignants,
  entreprises et stages, le suivi (étapes, réunions, observations, avancements,
  livrables) et les statistiques ; elle n'échange que des DTO, sans mot de passe.
- FR-3 : codes HTTP corrects : 200 lecture, 201 création, 204 suppression,
  400 validation, 401 non authentifié, 403 interdit, 404 introuvable, 409
  conflit (doublon, étudiant déjà en stage).
- FR-4 : CSRF protégé partout ; l'API expose `GET /api/csrf` et l'interface
  CSR envoie le jeton dans l'en-tête `X-CSRF-TOKEN`.
- FR-5 : interface CSR en HTML/CSS/JS natif avec `fetch` sous
  `static/csr/` : espace étudiant (stage, avancement, livrables, observations)
  et statistiques admin ; affichage par `textContent`, jamais `innerHTML`.
- FR-6 : données de démonstration insérées au démarrage uniquement si la base
  est vide (comptes ADMIN, ENSEIGNANT, ETUDIANT en clair dans le README).
- FR-7 : erreurs rendues en JSON homogène pour `/api/**` et en page Thymeleaf
  pour le SSR.

## 5. Contraintes non fonctionnelles

- NFR-1 (environnement) : développement sous Eclipse + Spring Tools, Windows,
  MySQL XAMPP (3306, root, mot de passe vide) ; pas de dossier ni instruction
  VS Code ; `.project`, `.classpath`, `.settings/`, `target/`, `bin/`, `.env`
  dans `.gitignore`.
- NFR-2 (pile technique) : Java 21, Spring Boot parent 3.5.16, jar Maven
  `spring.stages:gestion-stages`, dépendances web, data-jpa, thymeleaf,
  validation, security, devtools, thymeleaf-layout-dialect, mysql-connector-j ;
  tests avec spring-boot-starter-test, spring-security-test, h2. Pas de Lombok
  ni MapStruct.
- NFR-3 (architecture) : couches contrôleur → métier → repository ; interfaces
  `IXxxMetier` ; entités dans `spring.stages.model`, etc., conformément au plan
  de packages du steering ; conversions entité/DTO et transactions dans le
  métier.
- NFR-4 (persistance) : MySQL en production via `application.properties`
  documenté ; H2 pour les tests avec `src/test/resources/application.properties`.
- NFR-5 (sécurité) : sessions stateful partagées SSR/CSR, `jdbcAuthentication`,
  BCrypt, pas de JWT ; mots de passe jamais renvoyés par l'API.
- NFR-6 (tests) : `@DataJpaTest` de persistance, tests des services, tests
  `MockMvc` des droits d'accès dont un étudiant tentant de lire le stage d'un
  autre ; `mvn test` doit réussir.
- NFR-7 (déploiement) : `Dockerfile` multi-étapes Java 21 ;
  `docker-compose.yml` avec MySQL 8.4, volume de données, healthcheck, `.env`
  et `.env.example` ; MySQL publié sur le port **3307** de la machine hôte.
- NFR-8 (documentation) : `README.md` (installation Eclipse/XAMPP puis Docker,
  comptes de démonstration, requêtes ARC), `docs/hypotheses.md`,
  diagrammes PlantUML et `docs/notes-rapport.md` conformes au code réel.
- NFR-9 (validation des dates) : `LocalDate`/`LocalDateTime` avec
  `@DateTimeFormat` ; date de fin de stage postérieure à la date de début.

## 6. Périmètre exclu

- Téléversement de fichiers (les livrables sont des liens).
- Authentification JWT ou API sans session.
- Notifications par email, export PDF.
- Toute fonctionnalité non listée dans les user stories ci-dessus.

## 7. Critères d'acceptation globaux

- `mvn test` réussit ; l'application démarre depuis Eclipse avec XAMPP.
- Chaque fonctionnalité des sections 3 fonctionne avec le bon rôle et est
  refusée aux autres rôles (403 côté API, page d'erreur côté SSR).
- `docker compose up --build` démarre l'application et sa base.
- Les diagrammes et documents du rapport correspondent au code livré.
