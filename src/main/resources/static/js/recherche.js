// Barre de recherche du haut : les résultats de l'API s'affichent pendant la saisie.
// Sans JavaScript, la touche Entrée ouvre la page des résultats (RechercheController).

const formulaireRecherche = document.querySelector(".barre-recherche");

if (formulaireRecherche) {
  const champ = formulaireRecherche.querySelector("input");
  const liste = creer("ul", "resultats suggestions");
  liste.hidden = true;
  formulaireRecherche.append(liste);
  let attente = null;
  let choisi = -1; // -1 : Entrée ouvre la page des résultats

  const fermer = () => { liste.hidden = true; choisi = -1; };

  const creerResultat = (r) => {
    const lien = creer("a", "", "", [
      creer("span", "", "", [creer("strong", "", r.titre), creer("small", "", r.detail)]), creer("em", "", r.type)]);
    lien.href = RACINE + r.lien.slice(1);
    return creer("li", "", "", [lien]);
  };

  const chercher = async () => {
    const motCle = champ.value.trim();
    if (!motCle) {
      fermer();
      return;
    }
    const resultats = await appelApi("GET", "/recherche?motCle=" + encodeURIComponent(motCle));
    if (motCle !== champ.value.trim()) {
      return; // le texte a changé pendant la recherche
    }
    choisi = -1;
    liste.replaceChildren(...resultats.slice(0, 7).map(creerResultat));
    if (resultats.length === 0) {
      liste.append(creer("li", "discret", "Aucun résultat."));
    } else if (resultats.length > 7) {
      liste.append(creer("li", "discret", "Entrée pour voir les " + resultats.length + " résultats"));
    }
    liste.hidden = false;
  };

  const marquer = (ecart) => {
    const liens = [...liste.querySelectorAll("a")];
    if (liens.length === 0) {
      return;
    }
    choisi = (choisi + ecart + liens.length) % liens.length;
    liens.forEach((lien, i) => lien.classList.toggle("choisi", i === choisi));
  };

  champ.addEventListener("input", () => {
    clearTimeout(attente);
    attente = setTimeout(() => chercher().catch((e) => notifier(e.message, false)), 200);
  });
  champ.addEventListener("keydown", (e) => {
    if (!liste.hidden && (e.key === "ArrowDown" || e.key === "ArrowUp")) {
      e.preventDefault();
      marquer(e.key === "ArrowDown" ? 1 : choisi < 0 ? 0 : -1);
    } else if (e.key === "Escape") {
      fermer();
    }
  });
  formulaireRecherche.addEventListener("submit", (e) => {
    const lien = liste.querySelectorAll("a")[choisi];
    if (lien && !liste.hidden) {
      e.preventDefault();
      lien.click();
    } else if (!champ.value.trim()) {
      e.preventDefault();
    }
  });
  // un lien vers la page déjà ouverte (#reunions) ne la recharge pas : il faut fermer la liste
  liste.addEventListener("click", fermer);
  document.addEventListener("click", (e) => {
    if (!formulaireRecherche.contains(e.target)) {
      fermer();
    }
  });
}
