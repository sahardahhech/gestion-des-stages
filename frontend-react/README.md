# Espaces enseignant et administrateur en React

Code source des pages `http://localhost:8080/csr/enseignant` (compte `enseignant1`) et
`http://localhost:8080/csr/admin` (compte `admin`).

Les fichiers déjà construits sont dans `src/main/resources/static/csr/react`. **Pour lancer
l'application, il n'y a rien à installer ici.** Node.js 22 est nécessaire seulement pour modifier
les pages :

```
cd frontend-react
npm install
npm run build
```

Ensuite, faire `Refresh` (F5) sur le projet dans Eclipse.

| Fichier | Rôle |
|---|---|
| `src/main.jsx` | démarre React dans `<div id="racine">` |
| `src/App.jsx` | lit les étudiants et les stages, garde l'étudiant choisi |
| `src/ListeEtudiants.jsx` | liste et filtre (nom, spécialité, sujet, société) |
| `src/DetailStage.jsx` | stage choisi : présentation, courbe, livrables |
| `src/Etapes.jsx`, `src/Reunions.jsx`, `src/Observations.jsx` | actions de l'encadrant |
| `src/admin/AppAdmin.jsx` | espace administrateur : lit les stages, filtre, change un statut |
| `src/admin/Colonne.jsx`, `src/admin/Graphiques.jsx` | un statut avec ses stages, statistiques |
| `src/outils.js` | fonctions communes : API, messages, dates |
