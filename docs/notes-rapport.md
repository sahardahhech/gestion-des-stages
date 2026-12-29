# Notes pour le rapport

Base de travail, à rédiger et compléter par l'équipe (15 à 20 pages hors annexes).
Les passages **À COMPLÉTER** ne peuvent venir que de vous.

## 1. Introduction et cahier des charges

- **Contexte :** un établissement universitaire suit ses étudiants en stage.
- **Objectif :** réunir au même endroit les étudiants, les entreprises, les encadrants et le suivi.
- **Acteurs :** administrateur pédagogique, enseignant encadrant, étudiant stagiaire.

| Acteur | Exigences fonctionnelles | Où dans l'application |
|---|---|---|
| Administrateur | gérer étudiants et enseignants | `/etudiants/index`, `/enseignants/index` |
| | gérer les entreprises | `/entreprises/index` |
| | affecter un enseignant à un étudiant | liste « Enseignant encadrant » de la fiche étudiant |
| | consulter les stages et leurs statistiques | `/stages/index`, `/statistiques/index` |
| | chercher un étudiant, un enseignant, un stage ou une entreprise, puis ouvrir sa fiche | barre du haut, `/recherche`, `/etudiants/fiche`, `/enseignants/fiche`, `/entreprises/fiche` |
| | filtrer les étudiants (nom, spécialité, sujet, société) et les stages (sujet, société, étudiant) | formulaire de recherche des deux listes |
| Enseignant | consulter les étudiants affectés | `/suivi/mes-etudiants`, `/csr/enseignant` |
| | gérer les réunions, observations, recommandations | page du stage |
| | valider les étapes | page du stage, bouton « Valider » |
| Étudiant | consulter son stage et les observations | `/suivi/mon-stage` |
| | déclarer son avancement, déposer un lien | `/avancements/form`, `/livrables/form` |
| Les trois | s'écrire (ajout de l'équipe) | `/messages/index` |
| Les trois | envoyer une notification (ajout de l'équipe) | `/notifications/form` |
| Les trois | voir les dates importantes (ajout de l'équipe) | calendrier de l'accueil |
| Les trois | être prévenus des événements (ajout de l'équipe) | cloche, `/notifications/index` |

**Exigences non fonctionnelles :** mots de passe hachés, accès selon le rôle et selon les données,
code en couches, déploiement avec Docker.

Les hypothèses de l'équipe sont dans `hypotheses.md`.

## 2. Architecture logicielle

- **Style :** architecture en couches dans une application Spring Boot unique, avec MVC pour les pages.
- **Découpage logique :** contrôleur, métier, repository, modèle, plus DTO et exceptions.
- **Découpage physique :** navigateur, serveur d'application (Tomcat intégré), serveur MySQL.
- **Justification :** la taille du projet ne demande pas plusieurs services. Les interfaces métier
  gardent un code modulaire et servent à la fois au SSR et à l'API.

## 3. Conception UML

Les sources `.puml` et les images `.png` sont dans `docs/diagrammes`. Après une modification du code,
mettre à jour le `.puml` et régénérer l'image avec PlantUML.

### Paquetages (`paquetages.puml`)

Il montre les six paquetages et leurs dépendances. Les contrôleurs ne connaissent que les interfaces du métier, et seul le métier utilise les repositories. Ce découpage du cours permet de modifier une couche sans toucher aux autres.

### Classes du modèle (`classes-model.puml`)

Il montre les entités et leurs relations. `Personne` regroupe les attributs communs ; la stratégie `JOINED` évite les colonnes vides d'une table unique. Le suivi est lié au stage par composition : il disparaît avec lui (`cascade = ALL`, `orphanRemoval`). `Message` est lié à un stage (étudiant et encadrant) ou à une personne (échange avec l'administration), jamais aux deux. `Notification` peut être liée à un stage. Les deux sont liés au compte (`User`) de leur auteur ou de leur destinataire.

### Classes de la couche repository (`classes-repository.puml`)

Il montre les interfaces Spring Data. Les méthodes requêtes suffisent presque partout ; `@Query` est réservé aux étudiants sans stage, aux statistiques, au nombre de messages non lus et aux recherches avec filtre.

### Classes de la couche métier (`classes-metier.puml`)

Il montre les interfaces et leurs implémentations. `ICompteMetier` évite de répéter la gestion des comptes pour les étudiants et les enseignants. `IAccesMetier` centralise le contrôle d'accès aux données. `IRechercheMetier` cherche dans les données que le rôle peut voir. `INotificationMetier` est appelé par les autres services quand un événement se produit.

### Classes de la couche contrôleur (`classes-controller.puml`)

Il montre les deux familles de contrôleurs. Elles utilisent les mêmes interfaces métier : une règle n'est écrite qu'une fois pour le SSR et l'API.

### Déploiement (`deploiement.puml`)

Il montre les deux environnements : Eclipse avec XAMPP pour développer, Docker pour déployer. Le même code fonctionne dans les deux cas grâce aux variables `DB_URL`, `DB_USER` et `DB_PASSWORD`. Le volume conserve les données si le conteneur est recréé.

### Séquence SSR (`sequence-ssr.puml`)

Il montre la création d'un stage. Le serveur valide les champs, applique les règles métier, puis renvoie une page HTML. La redirection après l'enregistrement évite un double envoi si la page est rechargée.

### Séquence CSR (`sequence-csr.puml`)

Il montre la déclaration d'un avancement. Le navigateur échange du JSON avec l'API et met à jour un seul tableau. Le stage est trouvé à partir du compte connecté, jamais d'un identifiant envoyé par le navigateur.

## 4. Réalisation technique

**Technologies :** Java 21, Spring Boot 3.5.16, Spring MVC, Spring Data JPA (Hibernate), Thymeleaf,
Spring Security, Bootstrap 3.4.1, JavaScript, React 19 (espaces enseignant et administrateur), MySQL, H2 pour les tests, Maven, Docker.

### Endpoints REST

| Méthode et URL | Rôle | Codes |
|---|---|---|
| `GET /api/csrf`, `GET /api/compte` (nom affiché) | connecté | 200 |
| `GET`, `POST /api/etudiants` ; `GET`, `PUT`, `DELETE /api/etudiants/{id}` | ADMIN | 200, 201, 204 |
| Mêmes opérations sur `/api/enseignants` et `/api/entreprises` | ADMIN | 200, 201, 204 |
| `GET`, `POST /api/stages` ; `PUT`, `DELETE /api/stages/{id}` | ADMIN | 200, 201, 204 |
| `GET /api/stages/{id}` | ADMIN, encadrant, étudiant concerné | 200 |
| `GET /api/stages/{id}/etapes`, `/reunions`, `/observations`, `/avancements`, `/livrables` | ADMIN, encadrant, étudiant concerné | 200 |
| `GET /api/mes-etudiants`, `GET /api/mes-stages` | ENSEIGNANT, ses étudiants seulement | 200 |
| `PUT /api/etapes/{id}/validation` | encadrant du stage | 200 |
| `POST /api/reunions` ; `PUT`, `DELETE /api/reunions/{id}` | encadrant du stage | 201, 200, 204 |
| `POST /api/observations` | encadrant du stage | 201 |
| `GET /api/mon-stage` | ETUDIANT | 200 |
| `POST /api/mon-stage/avancements`, `POST /api/mon-stage/livrables` | ETUDIANT | 201 |
| `GET /api/statistiques/statut`, `/entreprise`, `/enseignant` | ADMIN | 200 |
| `GET /api/messages` (conversations) | connecté, pour ses conversations | 200 |
| `GET`, `POST /api/messages/{cle}` ; `PUT /api/messages/{cle}/lecture` | `stage-3` : l'étudiant du stage et son encadrant ; `personne-12` : cette personne et ADMIN | 200, 201, 204 |
| `GET /api/recherche?motCle=` | connecté, selon son rôle | 200 |
| `GET /api/evenements`, `?stageId=` | connecté, selon son rôle | 200 |
| `GET /api/notifications`, `/api/notifications/nombre` | connecté, pour ses propres notifications | 200 |
| `PUT /api/notifications/{id}/lecture`, `PUT /api/notifications/lecture` | destinataire | 200, 204 |

Erreurs, toujours au même format : 400 (données invalides), 401 (non connecté), 403 (accès refusé),
404 (introuvable), 409 (conflit).

```json
{ "code": 409, "message": "Cet étudiant a déjà un stage", "erreurs": [] }
```

### Persistance

Entités JPA, relations bidirectionnelles avec `mappedBy`, héritage `JOINED`, cascades seulement
quand l'élément ne peut pas exister seul. Les tables sont créées par `ddl-auto=update`.

### Validation et erreurs

- Champs : annotations `jakarta.validation` et `@Valid`.
- Règles métier : exceptions levées par la couche métier.
- SSR : message sous le champ, ou page `error.html`. API : `ErreurDTO` en JSON.

### Interface

La première page (`/`, vue `bienvenue.html`) est publique. Son titre, « De jour en jour, jusqu'au grand jour », est accompagné de
cinq lignes qui rappellent une portée de musique : chaque étape du stage y est une note. Le dessin est un SVG de
`fragments.html`, animé en CSS et réutilisé par la page de connexion.

L'interface est claire et légère : un dégradé doux en fond, des panneaux arrondis et une écriture fine.
Le tableau de bord montre sur un seul écran la liste des stages, le stage choisi, le calendrier et les statuts.

Le thème est dans `mon_style.css`, chargé après Bootstrap 3. La police (Hanken Grotesk) et les icônes (Lucide)
sont dans le projet : l'affichage fonctionne sans Internet. Chaque rôle a son tableau de bord. Les pages
s'adaptent au téléphone.

### Sécurité

- Session partagée entre SSR et CSR, comptes lus en base, mots de passe BCrypt.
- Trois contrôles successifs :
  1. l'URL (`SecurityConfig`) : chaque interface est fermée aux autres rôles, y compris les pages CSR ;
  2. la méthode du contrôleur (`@Secured`) ;
  3. les données (`AccesMetierImpl`) : un enseignant ne voit que ses étudiants, un étudiant que son stage, et une conversation n'est lisible que par ses deux participants (même l'administrateur reçoit 403).
- En-tête `Content-Security-Policy` : le navigateur n'exécute que les scripts de l'application.
- Cookie de session `HttpOnly` et `SameSite=Lax`, session fermée après 30 minutes d'inactivité (une page visible compte comme une activité, car la cloche interroge le serveur).
- Jeton CSRF pour toutes les écritures.

### Filtres de recherche

- Le formulaire envoie `critere` (le champ choisi, vide pour tous) et `motCle`. Exemple : `/etudiants/index?critere=societe&motCle=logiciels`.
- La requête est écrite avec `@Query` dans `EtudiantRepository` et `StageRepository`. Elle passe par le stage pour atteindre le sujet et la société. `left join` garde les étudiants sans stage.
- Les valeurs sont des paramètres nommés : il n'y a pas d'injection SQL possible. `FiltreRecherche` prépare le motif `%mot%`.
- La spécialité de l'étudiant est l'attribut `filiere`. Le filtre est conservé quand on change de page.

### Espaces enseignant et administrateur en React

- Pages `/csr/enseignant` et `/csr/admin`, sources dans `frontend-react`.
- CSR ne veut pas dire « sans HTML » : le serveur envoie une page HTML presque vide (`<div id="racine">`), puis JavaScript construit le contenu dans le navigateur avec les données de l'API. En SSR, Thymeleaf envoie la page déjà remplie.
- Espace administrateur : `AppAdmin` (stages et filtre), `Colonne` (un statut, glisser-déposer), `Graphiques`.
- L'espace étudiant reste en JavaScript simple : on peut comparer les deux façons de faire du CSR.
- React découpe la page en composants : `App` (données et étudiant choisi), `ListeEtudiants` (filtre), `DetailStage`, `Etapes`, `Reunions`, `Observations`.
- `useState` garde les données : quand elles changent, React redessine seulement ce qui a changé. `useEffect` lit l'API à l'ouverture.
- La liste est filtrée dans le navigateur, à chaque lettre. Dans les pages de l'administrateur, c'est la base qui filtre, car la liste est paginée.
- Après une action, seule la partie concernée est relue avec `GET /api/stages/{id}/...`.
- `npm run build` (Vite) produit un fichier par espace, et un fichier commun pour React, dans `static/csr/react`. Ils sont livrés avec le projet : Eclipse et Docker n'ont pas besoin de Node.js.
- La sécurité ne change pas : même session, même jeton CSRF, et le serveur vérifie chaque droit.

### Messagerie et notifications

- Deux sortes de conversations (`Message`) : par stage, entre l'étudiant et son encadrant ; par personne, avec l'administration. La clé `stage-3` ou `personne-12` désigne la conversation, et `MessagerieMetierImpl.trouver` vérifie l'accès pour toutes les actions. `js/messagerie.js` envoie un message et lit les nouveaux toutes les 4 secondes avec `fetch`. Sans JavaScript, le formulaire de la page fonctionne aussi.
- Le texte est affiché avec `th:text` et `textContent` : du HTML écrit dans un message n'est jamais exécuté.
- Une notification est créée dans la couche métier, dans la même transaction que l'action. Si l'action échoue, la notification n'existe pas.

| Événement | Personne prévenue |
|---|---|
| message | l'autre participant (une seule notification tant qu'elle n'est pas lue) |
| réunion ajoutée, modifiée ou annulée ; observation ; étape validée | étudiant |
| avancement déclaré, livrable déposé | encadrant |
| stage créé, statut changé, nouvel encadrant | étudiant et encadrant |
| toutes les étapes validées | administrateurs |
| information écrite dans `/notifications/form` | destinataires choisis : la liste dépend du rôle et le métier la vérifie |

- `js/notifications.js` demande `/api/notifications/nombre` toutes les 15 secondes quand la page est visible. Nous interrogeons le serveur à intervalle régulier au lieu d'utiliser WebSocket : c'est plus simple et suffisant ici.
- `supprimerEchanges` efface les messages et les notifications d'un compte avant sa suppression, à cause des clés étrangères.
- `schema-mysql.sql` est lancé à chaque démarrage, après Hibernate : `ddl-auto=update` ajoute les colonnes, mais ne rend pas une colonne facultative. Les données déjà enregistrées sont gardées.

### Graphiques dynamiques

- `static/js/graphiques.js` dessine un cercle (stages par statut) et des lignes de points, un point par stage (par entreprise et par enseignant), sans bibliothèque externe.
- Il lit `/api/statistiques/*` toutes les 5 secondes quand la page est visible. Il sert à l'accueil (section « Statistiques », fermée au départ), à la page Statistiques et à la page Statuts.
- Dans la page CSR, glisser un stage dans une autre colonne (ou choisir son statut dans la liste) envoie `PUT /api/stages/{id}`, puis redessine les graphiques sans recharger la page.
- `StatDetailDTO` ajoute à chaque ligne le nombre de stages en attente, en cours et terminés.

### Interface

- `js/bureau.js` : pages d'accueil. La liste des stages est faite par le serveur ; au clic, le stage choisi est lu avec `GET /api/stages/{id}` et `/etapes`, sans recharger la page. Le calendrier lit `/api/evenements` : débuts, fins, étapes et réunions des stages en cours.
- `js/graphiques.js` : courbe d'avancement d'un stage, qui monte à chaque étape validée, complétée par un trait pointillé qui montre ce qui reste à faire jusqu'à la fin du stage.
- `js/recherche.js` : barre de recherche de toutes les pages. Les résultats de `/api/recherche` s'affichent pendant la saisie ; Entrée ouvre `/recherche`, ou directement la fiche si le nom est complet. L'administrateur cherche dans toutes les données, l'enseignant dans ses étudiants et leurs stages, l'étudiant dans son propre stage. Les droits sont ceux de l'API.
- `js/interface.js` : lien actif du menu, confirmations et chiffres animés.
- `Stage` calcule `duree`, `joursRestants` et `tempsEcoule` à partir des dates, et `pourcentage` à partir des étapes validées. Rien n'est ajouté en base.
- `templates/fragments.html` : blocs réutilisés par plusieurs pages avec `th:fragment`.

## 5. Collaboration et intégration

- Branches prévues : voir `tasks.md`. **À COMPLÉTER :** adresse du dépôt GitHub, branches et Pull Requests réelles.
- **À COMPLÉTER :** répartition réelle du travail.
- **À COMPLÉTER :** conflits rencontrés et leur résolution.

## 6. Tests et déploiement

| Classe de test | Ce qu'elle vérifie |
|---|---|
| `PersistanceTest` (6 tests) | héritage, cascades, contraintes, recherches, comptages |
| `ReglesMetierTest` (14 tests) | calcul du temps écoulé, pourcentage selon les étapes validées, échéances après un changement de dates, statistiques après un changement de statut, filtres de recherche, un seul stage, dates, doublons, mots de passe, droits sur les données |
| `DroitsAccesTest` (55 tests) | connexion, rôles sur les pages et l'API, recherche, calendrier, CSRF, codes HTTP |
| `MessagerieNotificationTest` (9 tests) | première page publique, messages lus et non lus, conversations privées, échanges avec l'administration, destinataires des notifications, suppression d'un compte |
| `GestionStagesApplicationTests` (1 test) | classe de démarrage |

- **À COMPLÉTER :** capture du résultat de `mvn test` sur votre poste.
- **À COMPLÉTER :** captures des trois espaces et de l'interface CSR.

### Stratégie de tests

- Les tests de persistance utilisent `@DataJpaTest`. Les tests des règles et des droits démarrent toute l'application. Tous utilisent une base H2 en mémoire : ils ne touchent pas à la base MySQL.
- Résultat attendu : 85 tests, 0 échec, avec `mvn test`.

### Configuration Docker

| Fichier | Rôle |
|---|---|
| `Dockerfile` | étape 1 : Maven et Java 21 construisent le jar ; étape 2 : image finale avec le JRE et le jar seulement. L'image est plus légère et ne contient ni Maven ni le code source |
| `docker-compose.yml` | démarre trois services : `db` (MySQL 8.4), `app` (notre image) et `nginx` (serveur web) |
| `nginx/default.conf` | reverse proxy : Nginx reçoit les requêtes du navigateur et les transmet à `app` |
| `.env` | utilisateur et mots de passe de la base. Il n'est pas envoyé sur GitHub ; `.env.example` sert de modèle |
| `.dockerignore` | fichiers inutiles pour construire l'image |

- **Réseau :** Compose crée un réseau privé. `app` joint la base avec le nom du service, `db`, sur le port 3306. Le port 8080 de la machine mène à Nginx, qui transmet les requêtes à `app` ; `app` n'est pas accessible directement. Le port 3307 de la base est accessible depuis la machine seulement.
- **Configuration :** `application.properties` lit `DB_URL`, `DB_USER` et `DB_PASSWORD`. Sans ces variables, il utilise XAMPP. Le même code sert donc dans Eclipse et dans Docker.
- **Ordre de démarrage :** `healthcheck` interroge MySQL. Avec `depends_on: service_healthy`, `app` attend que la base réponde.
- **Données :** le volume `mysql_data` garde la base quand les conteneurs sont supprimés.
- **Sécurité :** l'application ne tourne pas en root dans le conteneur, et aucun mot de passe de la base n'est écrit dans le code.
- **Schéma :** au démarrage, Hibernate crée ou complète les tables, puis `schema-mysql.sql` est exécuté. Si la base est vide, `DonneesDemo` ajoute les comptes de démonstration.

### Procédure d'installation

1. Installer et démarrer Docker Desktop.
2. Récupérer le projet, puis copier `.env.example` sous le nom `.env` et choisir les mots de passe.
3. Lancer `docker compose up --build -d` dans le dossier du projet.
4. Vérifier avec `docker compose ps`, puis ouvrir `http://localhost:8080`.

Les commandes utiles et les erreurs courantes sont dans `README.md`.

- **À COMPLÉTER :** capture de `docker compose ps` et de l'application ouverte avec Docker sur votre poste.
