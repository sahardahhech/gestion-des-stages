// Comportements communs à toutes les pages (creer, notifier : voir csr/js/app.js). Aucune règle de sécurité ici : tout est vérifié par le serveur.

// Lien actif du menu : on compare le début de l'adresse, par exemple /etudiants
document.querySelectorAll(".menu a").forEach((lien) => {
  const cible = lien.pathname.split("/");
  const page = window.location.pathname.split("/");
  const exact = cible[1] === "suivi" || cible[1] === "csr";
  const actif = exact ? lien.pathname === window.location.pathname : cible[1] === page[1];
  if (actif) {
    lien.setAttribute("aria-current", "page");
  }
});

// Confirmation avant une suppression ou une déconnexion
const fenetre = document.getElementById("confirmation");
let formulaireEnAttente = null;

document.querySelectorAll("form[data-confirmation]").forEach((formulaire) => {
  formulaire.addEventListener("submit", (evenement) => {
    evenement.preventDefault();
    formulaireEnAttente = formulaire;
    document.getElementById("confirmation-texte").textContent = formulaire.dataset.confirmation;
    fenetre.querySelector("[data-reponse=oui]").textContent = formulaire.dataset.action || "Supprimer";
    fenetre.showModal();
  });
});

fenetre.querySelector("[data-reponse=non]").addEventListener("click", () => fenetre.close());
fenetre.querySelector("[data-reponse=oui]").addEventListener("click", () => {
  fenetre.close();
  // submit() n'appelle pas de nouveau l'écouteur ci-dessus
  formulaireEnAttente.submit();
});

// ---------- éléments utilisés par les autres scripts ----------

function creerIcone(nom) {
  const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
  use.setAttribute("href", RACINE + "img/icones.svg#" + nom);
  svg.setAttribute("class", "icone");
  svg.setAttribute("aria-hidden", "true");
  svg.append(use);
  return svg;
}

function creerBouton(classe, contenu, action) {
  const bouton = creer("button", classe, "", contenu);
  bouton.type = "button";
  bouton.addEventListener("click", action);
  return bouton;
}

// sur téléphone, le lien de la page ouverte est amené au milieu du menu
const lienActif = document.querySelector(".menu a[aria-current]");
if (lienActif) {
  const menu = lienActif.parentElement;
  menu.scrollLeft = lienActif.offsetLeft - (menu.clientWidth - lienActif.offsetWidth) / 2;
}

// ---------- message de succès du serveur affiché en notification ----------

document.querySelectorAll(".contenu > .alert-success").forEach((alerte) => {
  notifier(alerte.textContent.trim(), true);
  alerte.remove();
});

// ---------- chiffres qui défilent jusqu'à leur valeur ----------

if (!window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
  document.querySelectorAll("[data-compteur]").forEach((element) => {
    const valeur = Number(element.textContent);
    const depart = performance.now();
    function avancer(maintenant) {
      const temps = Math.min((maintenant - depart) / 900, 1);
      element.textContent = Math.round(valeur * (1 - (1 - temps) ** 3));
      if (temps < 1) {
        requestAnimationFrame(avancer);
      }
    }
    if (valeur > 0 && !document.hidden) {
      requestAnimationFrame(avancer);
    }
  });
}
