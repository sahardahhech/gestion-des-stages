# Gestion des stages et du suivi des étudiants

Mini-projet Spring Boot : une application pour l'administrateur pédagogique, les
enseignants encadrants et les étudiants stagiaires.

Java 21, Spring Boot 3.5.16, Spring Data JPA, Thymeleaf, Spring Security, MySQL,
Bootstrap 3, JavaScript (`fetch`), React et Docker.

## Lancer avec Eclipse et XAMPP

1. Dans XAMPP, démarrer **MySQL**. La base `gestion_stages` est créée automatiquement.
2. Dans Eclipse : `File > Import > Maven > Existing Maven Projects`, puis choisir ce dossier.
3. Clic droit sur le projet : `Maven > Update Project` (`Alt+F5`).
4. Clic droit sur le projet : `Run As > Spring Boot App`.
5. Ouvrir <http://localhost:8080>.

Arrêter l'application avec le bouton rouge avant de la relancer, pour libérer le port 8080.

## Comptes de démonstration

Ils sont créés au premier démarrage, si la base est vide.

| Rôle | Utilisateur | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Enseignant | `enseignant1`, `enseignant2` | `enseignant123` |
| Étudiant | `etudiant1`, `etudiant2`, `etudiant3` | `etudiant123` |

`etudiant1` a un stage avec un suivi complet. `etudiant3` n'a pas encore de stage.
Pour repartir de zéro : supprimer la base `gestion_stages` dans phpMyAdmin, puis relancer.

## Lancer avec Docker

1. Installer [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/), le démarrer
   et attendre qu'il affiche que le moteur est lancé.
2. Arrêter l'application dans Eclipse, pour libérer le port 8080. XAMPP peut rester allumé.
3. Ouvrir un terminal dans le dossier du projet, puis lancer :

```
copy .env.example .env
docker compose up --build -d
docker compose ps
```

Changer les mots de passe dans `.env` avant le premier démarrage. Le premier lancement télécharge les
images et les dépendances, il faut donc une connexion Internet. Quand `docker compose ps` montre `db`
avec `healthy`, `app` et `nginx` avec `Up`, ouvrir <http://localhost:8080>. Nginx reçoit les requêtes et
les transmet à l'application.

| Commande | Effet |
|---|---|
| `docker compose logs -f app` | affiche le journal de l'application (`Ctrl+C` pour quitter) |
| `docker compose down` | arrête tout et garde les données |
| `docker compose up --build -d` | reconstruit l'image après une modification du code |
| `docker compose down -v` | arrête tout et **supprime** la base Docker |

La base Docker est séparée de celle de XAMPP : elle commence avec les comptes de démonstration. Elle est
visible sur le port **3307** de la machine.

| Problème | Solution |
|---|---|
| `port is already allocated` (8080) | arrêter l'application dans Eclipse |
| `502 Bad Gateway` | l'application démarre encore : attendre 20 secondes et recharger la page |
| `Copier .env.example en .env` | le fichier `.env` manque |
| `Cannot connect to the Docker daemon`, ou erreur `dockerDesktopLinuxEngine` | démarrer Docker Desktop |
| `Access denied` après un changement de `.env` | les mots de passe sont enregistrés au premier démarrage : remettre les anciens, ou `docker compose down -v` (efface la base) |

## Lancer les tests

`mvn test`, ou dans Eclipse `Run As > JUnit Test`. Les tests utilisent une base H2 en mémoire :
XAMPP n'est pas nécessaire.

Sur GitHub, le fichier `.github/workflows/verification.yml` lance ces tests à chaque Pull Request, puis
démarre l'application avec Docker Compose et ouvre la page de connexion. Le résultat s'affiche en bas de
la Pull Request, avant la fusion.

## Organisation du code

| Package `spring.stages` | Rôle |
|---|---|
| `controller` | pages Thymeleaf (`XxxController`) et API (`XxxRESTController`) |
| `metier` | interfaces `IXxxMetier` et implémentations : règles, droits, transactions |
| `repository` | accès à la base avec Spring Data JPA |
| `model` | entités JPA et enums |
| `dto` | objets échangés par l'API |
| `exception` | exceptions métier et gestion des erreurs |

Un contrôleur appelle le métier, qui appelle le repository. L'interface CSR est dans
`src/main/resources/static/csr`. Les espaces enseignant et administrateur sont faits avec React : leurs sources
sont dans `frontend-react`, et les fichiers construits sont déjà dans `static/csr/react`. Node.js est
utile seulement pour les modifier (voir `frontend-react/README.md`).

## Tester l'API avec ARC

L'API utilise la même session que le site. Il faut donc envoyer le cookie de connexion :

1. Se connecter sur <http://localhost:8080/login> avec le navigateur.
2. Dans les outils du navigateur (`F12 > Application > Cookies`), copier la valeur de `JSESSIONID`.
3. Dans ARC, ajouter l'en-tête `Cookie: JSESSIONID=valeur`.
4. Pour `POST`, `PUT` et `DELETE`, appeler d'abord `GET /api/csrf`, puis ajouter l'en-tête
   `X-CSRF-TOKEN` avec la valeur de `token`.

| Requête | Compte | Résultat |
|---|---|---|
| `GET /api/etudiants` | admin | 200 |
| `POST /api/entreprises` | admin | 201 |
| `GET /api/statistiques/statut` | admin | 200 |
| `GET /api/mon-stage` | etudiant1 | 200 |
| `GET /api/stages/2` | etudiant1 | 403, ce n'est pas son stage |
| `GET /api/etudiants` sans cookie | aucun | 401 |

Exemple de corps pour `POST /api/entreprises` (`Content-Type: application/json`) :

```json
{
  "raisonSociale": "Nouvelle entreprise",
  "secteur": "Informatique",
  "adresse": "3 rue du Test, Sfax",
  "email": "contact@example.com",
  "telephone": "70000003"
}
```

La liste complète des URLs est dans `docs/notes-rapport.md`, les choix du projet dans
`docs/hypotheses.md` et les diagrammes PlantUML dans `docs/diagrammes`.
