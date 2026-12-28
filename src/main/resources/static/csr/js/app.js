// Fonctions communes à toutes les pages (SSR et CSR) : appels à l'API, création d'éléments, notifications.
// Les données sont toujours affichées avec textContent, jamais innerHTML.

// Adresse de l'application, quelle que soit la page ouverte (ce fichier est dans csr/js)
const RACINE = new URL("../../", document.currentScript.src).href;

// Appelle l'API REST et retourne le JSON reçu (null si la réponse est vide).
async function appelApi(methode, url, corps) {
  const options = { method: methode, headers: { Accept: "application/json" }, credentials: "same-origin" };
  if (corps) {
    // le jeton CSRF est obligatoire pour toute écriture
    const jeton = await appelApi("GET", "/csrf");
    options.headers[jeton.headerName] = jeton.token;
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(corps);
  }
  const reponse = await fetch(RACINE + "api" + url, options);
  if (reponse.status === 401) {
    // session absente ou expirée
    window.location.href = RACINE + "login";
    throw new Error("Vous devez vous connecter.");
  }
  const texte = await reponse.text();
  const json = texte ? JSON.parse(texte) : null;
  if (!reponse.ok) {
    const details = json && json.erreurs ? json.erreurs.join(" ; ") : "";
    throw new Error((json ? json.message : "Erreur " + reponse.status) + (details ? " : " + details : ""));
  }
  return json;
}

// Notification en bas de l'écran. Un succès disparaît tout seul, une erreur reste jusqu'à sa fermeture.
function notifier(texte, succes) {
  let zone = document.querySelector(".notifications");
  if (!zone) {
    zone = creer("div", "notifications");
    zone.setAttribute("aria-live", "polite");
    document.body.append(zone);
  }
  const fermer = creer("button", "", "×");
  fermer.type = "button";
  fermer.setAttribute("aria-label", "Fermer");
  const notification = creer("div", "notification " + (succes ? "succes" : "echec"), "", [creer("span", "", texte), fermer]);
  fermer.addEventListener("click", () => notification.remove());
  zone.append(notification);
  if (succes) {
    setTimeout(() => notification.remove(), 5000);
  }
}

function ecrire(id, texte) {
  document.getElementById(id).textContent = texte || "";
}

// Crée un élément HTML avec une classe, un texte et des enfants.
function creer(balise, classe, texte, enfants = []) {
  const element = document.createElement(balise);
  element.className = classe || "";
  element.textContent = texte ?? "";
  element.append(...enfants);
  return element;
}

// Remplace le contenu d'une zone, avec un texte si la liste est vide.
function remplir(id, elements, texteVide) {
  document.getElementById(id).replaceChildren(
      ...(elements.length > 0 ? elements : [creer("p", "discret", texteVide)]));
}

// "2026-10-05" devient "05/10/2026"
function formaterDate(date) {
  return date ? date.split("-").reverse().join("/") : "";
}

// date du jour du navigateur au format attendu par <input type="date">
function dateDuJour() {
  const d = new Date();
  const deux = (n) => String(n).padStart(2, "0");
  return d.getFullYear() + "-" + deux(d.getMonth() + 1) + "-" + deux(d.getDate());
}

// Ajoute le jeton CSRF au formulaire de déconnexion du menu
document.querySelectorAll("form[data-jeton]").forEach(async (formulaire) => {
  const jeton = await appelApi("GET", "/csrf");
  const champ = creer("input");
  champ.type = "hidden";
  champ.name = jeton.parameterName;
  champ.value = jeton.token;
  formulaire.append(champ);
});

// Pages CSR : le nom de la personne connectée vient de l'API (dans les autres pages, Thymeleaf l'écrit)
const nomCompte = document.querySelector(".compte-nom strong:empty");
if (nomCompte) {
  appelApi("GET", "/compte").then((compte) => {
    const initiale = document.querySelector(".compte .avatar");
    nomCompte.textContent = compte.nom;
    initiale.textContent = compte.nom[0];
    initiale.title = compte.nom;
  }).catch((e) => console.warn(e.message));
}
