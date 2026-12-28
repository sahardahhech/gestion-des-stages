# Design — gestion des stages et du suivi des étudiants

Ce document découle de `requirements.md`. Les choix sont ceux du cours :
Spring MVC + Thymeleaf pour le SSR, Spring Data JPA, session Spring Security
partagée entre SSR et CSR, API REST échangeant des DTO. Les diagrammes
PlantUML de ce fichier servent aussi de base aux diagrammes du rapport
(`docs/`) ; ils seront tenus conformes au code réellement écrit.

## 1. Vue d'ensemble

Trois interfaces pour la même couche métier :

- **SSR** : contrôleurs `@Controller`, vues Thymeleaf, layout commun, formulaires
  validés côté serveur. Toutes les fonctionnalités des trois rôles.
- **API REST** sous `/api/...` : `@RestController`, DTO en entrée et en sortie,
  codes HTTP explicites. Mêmes services métier que le SSR.
- **CSR** : pages statiques dans `static/csr/`, JavaScript natif avec `fetch`,
  session et CSRF réutilisés. Espace étudiant et statistiques admin uniquement.

La couche métier porte la logique (unicité d'un stage, dates cohérentes,
contrôle d'accès aux données, transactions, conversions entité/DTO). Comme
dans le cours, les contrôleurs SSR valident directement les **entités** avec
`@Valid` + `BindingResult` ; seuls les contrôleurs REST échangent des **DTO**,
construits par le métier. Dans tous les cas, aucun contrôleur n'appelle un
repository.

## 2. Architecture en paquetages

```plantuml
@startuml diag_paquetages
title Organisation en paquetages

package "spring.stages" {
  class GestionStagesApplication
  class SecurityConfig
  class WebMVCConfig
}

package "spring.stages.model" {
  class "Entités JPA et enums" as model
}

package "spring.stages.repository" {
  interface "XxxRepository extends JpaRepository<Xxx, Long>" as repo
}

package "spring.stages.metier" {
  interface "IXxxMetier" as iface
  class "XxxMetierImpl (@Service)" as impl
}

package "spring.stages.dto" {
  class "DTO REST (sans mot de passe)" as dto
}

package "spring.stages.controller" {
  class "XxxController (@Controller, SSR)" as ctl
  class "XxxRESTController (@RestController)" as rest
}

package "spring.stages.exception" {
  class "Exceptions métier + GlobalExceptionHandler" as exc
}

ctl ..> iface : appelle
ctl ..> model : @Valid entité + BindingResult
rest ..> dto : utilise
rest ..> iface : appelle
iface <.. impl : implémente
impl ..> repo : appelle
impl ..> dto : convertit
impl ..> model : gère
repo ..> model : persiste
ctl ..> exc : traite via page d'erreur
rest ..> exc : traite via JSON
@enduml
```

**Commentaire.** Ce diagramme montre le découpage physique du code en
paquetages et les dépendances autorisées entre eux. Les flèches vont toujours
du haut vers le bas : un paquetage n'est connu que du paquetage
immédiatement au-dessus. Ce découpage est imposé par la méthode du cours ;
son intérêt est double : chaque couche est remplaçable et testable isolément
(les contrôleurs ne dépendent que des interfaces `IXxxMetier`), et les
responsabilités sont lisibles d'un coup d'œil dans le rapport — le paquetage
`dto` ne sert qu'à l'API REST, le paquetage `controller` ne touche ni
repository ni accès direct à la base.

## 3. Modèle de données

### 3.1 Entités et relations

```plantuml
@startuml diag_classes_model
title Diagramme de classes du domaine

abstract class Personne {
  # id : Long
  - nom : String
  - prenom : String
  - email : String
}
class User {
  - username : String  <<PK>>
  - password : String  <<BCrypt>>
  - actived : boolean
}
class Role {
  - role : String  <<PK>>
  - description : String
}
class Etudiant {
  - numeroInscription : String
  - filiere : String
  - niveau : String
}
class Enseignant {
  - specialite : String
  - grade : String
}
class Entreprise {
  - id : Long
  - raisonSociale : String
  - secteur : String
  - adresse : String
  - email : String
  - telephone : String
}
class Stage {
  - id : Long
  - sujet : String
  - description : String
  - dateDebut : LocalDate
  - dateFin : LocalDate
  - statut : StatutStage
}
class Etape {
  - id : Long
  - libelle : String
  - ordre : int
  - echeance : LocalDate
  - statut : StatutEtape
  - dateValidation : LocalDate
}
class Reunion {
  - id : Long
  - date : LocalDateTime
  - lieu : String
  - ordreDuJour : String
  - compteRendu : String
}
class Observation {
  - id : Long
  - type : TypeObservation
  - contenu : String
  - date : LocalDate
}
class Avancement {
  - id : Long
  - date : LocalDate
  - description : String
  - pourcentage : int
}
class Livrable {
  - id : Long
  - titre : String
  - description : String
  - lien : String
  - dateDepot : LocalDate
}

Personne <|-- Etudiant
Personne <|-- Enseignant
Personne "1" -- "1" User
User "0..*" -- "0..*" Role : USERS_ROLES
Etudiant "0..*" --> "0..1" Enseignant : encadrant
Etudiant "1" -- "0..1" Stage
Entreprise "1" --> "0..*" Stage
Stage "1" *-- "0..*" Etape
Stage "1" *-- "0..*" Reunion
Stage "1" *-- "0..*" Observation
Stage "1" *-- "0..*" Avancement
Stage "1" *-- "0..*" Livrable
@enduml
```

**Commentaire.** Ce diagramme représente les classes persistées et leurs
associations. L'héritage `Personne` / `Etudiant` / `Enseignant` suit le cours :
`@Inheritance(JOINED)` avec `@DiscriminatorColumn`, évite la duplication des
colonnes communes sans table fourre-tout. La composition (losange plein) vers
`Etape`, `Reunion`, `Observation`, `Avancement` et `Livrable` traduit le
`cascade = ALL, orphanRemoval = true` : ces éléments de suivi n'ont pas de sens
sans leur stage, ils disparaissent avec lui, et le code du stage reste
navigable dans un seul aller-retour vers la base. La relation `Etudiant ->
Stage` reste `@OneToOne` (hypothèse d'équipe H-1), ce qui rend immédiat le
contrôle « un étudiant n'a qu'un stage ».

### 3.2 Choix JPA

- Identifiants : `@Id @GeneratedValue private Long id`, sauf `User` (clé
  `username`) et `Role` (clé `role`), comme dans l'atelier Spring Security.
- Colonnes bornées (`@Column(length = ...)`) et validations Bean Validation sur
  les entités et les formulaires.
- Relations bidirectionnelles avec `mappedBy` côté propriétaire unique ;
  collections initialisées par `new ArrayList<>()` ; aucune relation dans les
  `toString()` (évite les boucles et les requêtes involontaires en session).
- Enums : `StatutStage` (`EN_ATTENTE`, `EN_COURS`, `TERMINE`),
  `StatutEtape` (`EN_ATTENTE`, `VALIDEE`), `TypeObservation`
  (`OBSERVATION`, `RECOMMANDATION`). Stockées en `VARCHAR` lisible
  grâce à `@JdbcTypeCode(SqlTypes.VARCHAR)`.
- `User` / `Role` : tables `users`, `role`, `USERS_ROLES` et `actived`,
  conformes aux requêtes `jdbcAuthentication()` du cours.
- Dates : `LocalDate` / `LocalDateTime`, affichage et saisie via
  `@DateTimeFormat` (pattern `yyyy-MM-dd`).

### 3.3 Schéma des tables personnes et comptes

`personne` (id, type_personne, nom, prenom, email, user_username) ; `etudiant`
(id = FK vers personne, numero_inscription, filiere, niveau, encadrant_id) ;
`enseignant` (id = FK vers personne, specialite, grade) ; `users` (username,
password, actived) ; `role` (role, description) ; `users_roles`
(user_username, roles_role). Les tables de suivi (`etape`, `reunion`,
`observation`, `avancement`, `livrable`) portent chacune une clé étrangère
`stage_id`. Le schéma est créé par `ddl-auto=update` en cours de développement.

## 4. Classes par couche

Les diagrammes à jour, conformes au code, sont dans `docs/diagrammes/`, avec
leurs commentaires dans `docs/notes-rapport.md`.

## 5. Sécurité

### 5.1 Authentification et rôles

- `SecurityConfig` avec `jdbcAuthentication()`, deux requêtes SQL : le compte
  (avec la colonne `actived`) et ses rôles. Mots de passe
  BCrypt ; bean `PasswordEncoder` en méthode `static`.
- `@EnableMethodSecurity(securedEnabled = true)` puis `@Secured("ROLE_ADMIN")`,
  `"ROLE_ENSEIGNANT"`, `"ROLE_ETUDIANT"` sur les contrôleurs.
- Page `/login` personnalisée (champ utilisateur, mot de passe, message
  d'erreur), succès vers `/accueil`, échec vers `/login?error`.
- Déconnexion par formulaire `POST /logout` dans le layout.

### 5.2 Contrôle d'accès aux données (défense en profondeur)

Le masquage des liens ne suffit pas ; chaque méthode métier vérifie l'identité
de l'utilisateur connecté (`Authentication` / `Principal`) :

- `ADMIN` : accès à tout.
- `ENSEIGNANT` : la liste de stages est filtrée par son identité d'enseignant ;
  toute action sur un stage dont l'étudiant n'est pas encadré par lui lève
  `AccesRefuseException`.
- `ETUDIANT` : `monStage()` renvoie le stage de l'étudiant
  connecté ; toute demande portant sur un autre stage lève
  `AccesRefuseException`.

### 5.3 Répartition des URLs

| URL | Accès |
|---|---|
| `/login`, `/css/**`, `/js/**`, `/img/**`, `/csr/js/**` | public (aucune donnée dans ces fichiers) |
| `/accueil`, `/csr/index.html`, `/api/csrf` | connecté |
| `/csr/admin` | ADMIN |
| `/csr/etudiant` | ETUDIANT |
| `/csr/enseignant` | ENSEIGNANT |
| `/etudiants/**`, `/enseignants/**`, `/entreprises/**`, `/stages/**`, `/statistiques/**` | ADMIN |
| `/suivi/mes-etudiants`, `/etapes/**`, `/reunions/**`, `/observations/**` | ENSEIGNANT |
| `/suivi/mon-stage`, `/avancements/**`, `/livrables/**` | ETUDIANT |
| `/suivi/stage?id=` | connecté, droits vérifiés dans le métier |
| `/api/**` | 401 JSON si non connecté ; 403 si mauvais rôle ou données d'autrui |

CSRF : activé partout. Les formulaires Thymeleaf utilisent `th:action`
(jeton automatique). L'API expose `GET /api/csrf` (retourne le `CsrfToken`,
c'est-à-dire valeur et paramètre), l'interface CSR renvoie l'en-tête
`X-CSRF-TOKEN` sur ses requêtes d'écriture.

## 6. API REST

Toutes les réponses sont du JSON. Erreurs homogènes :

```json
{ "code": 409, "message": "Cet étudiant a déjà un stage", "erreurs": [] }
```

Points d'accès prévus (préfixés par `/api`) :

| Ressource | Points d'accès | Rôles | Succès |
|---|---|---|---|
| CSRF | `GET /csrf` | connecté | 200 |
| Etudiants | `GET /etudiants`, `POST /etudiants`, `GET /etudiants/{id}`, `PUT /etudiants/{id}`, `DELETE /etudiants/{id}` | ADMIN | 200/201/204 |
| Enseignants | idem sous `/enseignants` | ADMIN | idem |
| Entreprises | idem sous `/entreprises` | ADMIN | idem |
| Stages | `GET /stages`, `POST /stages`, `GET /stages/{id}`, `PUT /stages/{id}`, `DELETE /stages/{id}` | ADMIN ; GET détaillé ouvert à l'enseignant propriétaire et à l'étudiant concerné | idem |
| Mon espace | `GET /mon-stage` | ETUDIANT | 200 |
| Suivi étudiant | `POST /mon-stage/avancements`, `POST /mon-stage/livrables` | ETUDIANT | 201 |
| Etapes | `GET /stages/{id}/etapes`, `PUT /etapes/{id}/validation` | GET : tous ceux qui voient le stage ; PUT : ENSEIGNANT du stage | 200 |
| Avancements, livrables | `GET /stages/{id}/avancements`, `GET /stages/{id}/livrables` | tous ceux qui voient le stage | 200 |
| Réunions | `GET /stages/{id}/reunions`, `POST /reunions`, `PUT /reunions/{id}`, `DELETE /reunions/{id}` | ENSEIGNANT du stage | idem |
| Observations | `GET /stages/{id}/observations`, `POST /observations` | GET : enseignant du stage ou étudiant concerné ; POST : ENSEIGNANT | idem |
| Statistiques | `GET /statistiques/statut`, `GET /statistiques/entreprise`, `GET /statistiques/enseignant` | ADMIN | 200 |

Codes d'erreur : 400 (DTO invalide, dates incohérentes), 401 (non authentifié), 403 (mauvais rôle
ou données d'autrui), 404 (identifiant inconnu), 409 (doublon,
étudiant déjà en stage, suppression impossible).

Le champ `motDePasse` est accepté en entrée, jamais renvoyé ; les DTO de sortie n'exposent que les
champs utiles (par exemple `StageDTO` avec le nom de l'étudiant et de
l'entreprise plutôt que les objets complets). La conversion entité/DTO se
fait dans la couche métier ; les contrôleurs REST ne voient jamais une
entité.

## 7. Pages SSR

Layout unique `layout.html` (barre de navigation dont le menu dépend du rôle,
fragment `content`, pied de page, formulaire de déconnexion `POST`), décoré par
chaque vue via `layout:decorate="~{layout}"` et `layout:fragment="content"`.

Actions par contrôleur, sur le modèle du cours : `/index` (liste paginée
`PageRequest.of(p, 6)`, attributs `pages`, `pageCourante`, `motCle`), `/form`,
`/save`, `/edit`, `/update`, `/delete`. Les formulaires soumettent des
entités validées par `@Valid` + `BindingResult`, avec retour au formulaire en
cas d'erreur, puis redirection avec un message de confirmation.

Vues (dossier `templates`) :

- Communes : `layout`, `login`, `error`.
- Tableaux de bord : `accueil/admin`, `accueil/enseignant`, `accueil/etudiant`.
- ADMIN : `etudiants/index|form`, `enseignants/index|form`,
  `entreprises/index|form`, `stages/index|form`, `statistiques/index`.
- Suivi : `suivi/stage` (page unique d'un stage, dont les boutons dépendent du
  rôle), `suivi/mes-etudiants`, `suivi/form-reunion`, `suivi/form-observation`,
  `suivi/form-avancement`, `suivi/form-livrable`.

Formulaires : `th:object`, `th:field`, `th:errors`, listes `select` pour les
enseignants (affectation), étudiants et entreprises (stage), statuts et types.
Suppression par bouton dans un formulaire `POST` avec `confirm()` JavaScript.
Chaque rôle dispose donc bien de ses pages SSR pour **toutes** ses
fonctionnalités ; l'API REST et la page CSR ne font que doubler l'espace
étudiant et les statistiques admin.

## 8. Interface CSR

Fichiers sous `src/main/resources/static/csr/` : `index.html` (liens vers les
deux espaces), `espace-etudiant.html`, `espace-enseignant.html` et
`espace-admin.html` (React, dossier `react`), `js/app.js`
(fonctions communes), `js/etudiant.js` ; styles repris de
`static/css`. Chaque page : chargement initial en
`fetch`, mise à jour du DOM uniquement par `textContent`, messages d'erreur
affichés sous forme de texte. Aucune donnée sensible (mot de passe) n'est
manipulée côté client.

## 9 à 11. Déploiement et séquences

Voir `docs/diagrammes/deploiement.puml`, `sequence-ssr.puml` et
`sequence-csr.puml`.

## 12. Données de démonstration

Insérées au démarrage uniquement si la base est vide (comptage sur `User`) :
comptes `admin`, `enseignant1`, `enseignant2`, `etudiant1` à `etudiant3` (mots de passe en clair listés
dans le README, stockés en BCrypt), deux
entreprises, deux stages dont un complet (étapes, une réunion,
une observation, un avancement, un livrable) pour que chaque espace ait des
données à montrer.

## 13. Tests

- `@DataJpaTest` (H2) : persistance des entités, héritage JOINED, cascades du
  stage, méthodes requêtes (`findByNomContainingIgnoreCase`,
  `existsByEtudiantId`, compteurs de statistiques).
- Tests métier (`@SpringBootTest`, H2) : unicité d'un stage par étudiant,
  dates inversées refusées, pourcentage hors 0..100 refusé, contrôle d'accès
  enseignant/étudiant.
- `MockMvc` + `spring-security-test` : droits par rôle, 401 sur `/api/**`
  anonyme, et un étudiant qui tente `GET /api/stages/{id}` du stage d'un autre
  reçoit 403 ; les écritures CSR échouent sans `X-CSRF-TOKEN` (403).
- Configuration de test : `src/test/resources/application.properties` avec
  source H2, sans dialecte MySQL.

## 14. Organisation Git

- Branche `main` stable, toujours démontrable ; chaque fonctionnalité part
  d'une branche courte `feature/...`, puis revient dans `main` par une Pull
  Request relue et fusionnée par l'utilisatrice elle-même.
- Le découpage par tâche de `tasks.md` fixe les noms de branches ; une tâche =
  une branche = une Pull Request, ce qui garde des diffs relisables.
- Ordre d'écriture : entités, repositories, interfaces `IXxxMetier` et DTO
  d'abord (le contrat), puis implémentations métier, puis contrôleurs SSR,
  API REST, pages CSR et enfin tests de droits, Docker et documents. Le
  détail figure dans `tasks.md`.

## 15. Décisions ouvertes

Rien de bloquant. Les hypothèses d'équipe (H-1 à H-10) et les adaptations du
cours sont consignées dans `docs/hypotheses.md` ; toute nouvelle ambiguïté y
sera ajoutée avec le même format.
