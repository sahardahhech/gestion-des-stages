// Graphiques des statistiques : un cercle, des points et une courbe, sans bibliothèque externe.
// Les données viennent de l'API REST (appelApi et creer sont dans csr/js/app.js).

const NOMS_STATUTS = ["En attente", "En cours", "Terminé"];
const DELAI = 5000; // actualisation toutes les 5 secondes
const TOUR = 2 * Math.PI * 88; // longueur du cercle de rayon 88
const ESPACE = 5;

// ---------- bulle affichée au survol ----------

const bulle = creer("div", "bulle");
bulle.hidden = true;
document.body.append(bulle);

function ajouterBulle(element) {
  element.addEventListener("mousemove", (e) => {
    bulle.textContent = element.dataset.bulle;
    bulle.style.left = Math.min(Math.max(e.clientX, 110), window.innerWidth - 110) + "px";
    bulle.style.top = e.clientY + "px";
    bulle.hidden = false;
  });
  element.addEventListener("mouseleave", () => { bulle.hidden = true; });
}

// ---------- cercle ----------

function creerSvg(balise, attributs) {
  const element = document.createElementNS("http://www.w3.org/2000/svg", balise);
  Object.entries(attributs).forEach(([nom, valeur]) => element.setAttribute(nom, valeur));
  return element;
}

// Les éléments sont créés une seule fois, ensuite seules les valeurs changent (transition CSS).
function dessinerCercle(zone, stats) {
  if (!zone.querySelector("svg")) {
    const svg = creerSvg("svg", { viewBox: "0 0 220 220", "aria-hidden": "true" });
    svg.append(creerSvg("circle", { cx: 110, cy: 110, r: 88, class: "rail" }));
    stats.forEach((s, i) => {
      // tourné d'un quart de tour pour commencer en haut
      const arc = creerSvg("circle", { cx: 110, cy: 110, r: 88, class: "arc arc-" + i,
        "stroke-dasharray": "0 " + TOUR, transform: "rotate(-90 110 110)" });
      ajouterBulle(arc);
      svg.append(arc);
    });
    const total = creer("div", "cercle-total", "", [creer("strong"), creer("small", "", "stages")]);
    const legende = creer("ul", "legende", "", stats.map((s, i) => creer("li", "", "", [
      creer("i", "part-" + i), creer("span", "", s.libelle), creer("strong"), creer("small")
    ])));
    zone.replaceChildren(creer("div", "cercle-dessin", "", [svg, total]), legende);
    zone.getBoundingClientRect(); // affiche le cercle vide, pour animer le premier dessin
  }
  const total = stats.reduce((somme, s) => somme + s.nombre, 0);
  zone.querySelector(".cercle-total strong").textContent = total;
  let debut = 0;
  stats.forEach((s, i) => {
    const part = total > 0 ? s.nombre / total : 0;
    const arc = zone.querySelector(".arc-" + i);
    // un petit espace sépare les statuts, sauf s'il n'y en a qu'un
    const trait = part === 1 ? TOUR : Math.max(part * TOUR - ESPACE, 0);
    arc.setAttribute("stroke-dasharray", trait + " " + TOUR);
    arc.setAttribute("stroke-dashoffset", -debut * TOUR);
    arc.dataset.bulle = s.libelle + " : " + s.nombre + " (" + Math.round(part * 100) + " %)";
    const ligne = zone.querySelectorAll(".legende li")[i];
    ligne.querySelector("strong").textContent = s.nombre;
    ligne.querySelector("small").textContent = Math.round(part * 100) + " %";
    debut += part;
  });
}

// ---------- points : une ligne par nom, un point par stage ----------

function dessinerPoints(zone, stats) {
  if (stats.length === 0) {
    zone.replaceChildren(creer("p", "discret", "Aucune donnée."));
    return;
  }
  zone.replaceChildren(creer("ul", "points", "", stats.map((s) => {
    const nombres = [s.enAttente, s.enCours, s.termines];
    const points = nombres.flatMap((nombre, i) => Array.from({ length: nombre }, () => creer("i", "part-" + i)));
    const ligne = creer("li", "", "", [
      creer("span", "", s.libelle), creer("div", "", "", points), creer("strong", "", String(s.nombre))]);
    ligne.dataset.bulle = s.libelle + " : " + nombres.map((n, i) => n + " " + NOMS_STATUTS[i].toLowerCase()).join(", ");
    ajouterBulle(ligne);
    return ligne;
  })));
}

// ---------- courbe d'avancement d'un stage ----------

// <div data-courbe="id du stage" data-debut="2026-10-01" data-fin="2027-01-31"></div>
async function dessinerCourbe(zone) {
  const etapes = await appelApi("GET", "/stages/" + zone.dataset.courbe + "/etapes");
  // chaque étape validée fait monter la courbe de la même hauteur
  const validees = etapes.filter((e) => e.dateValidation)
      .sort((a, b) => a.dateValidation.localeCompare(b.dateValidation))
      .map((e, i) => ({ date: e.dateValidation, libelle: e.libelle, pourcentage: Math.floor((i + 1) * 100 / etapes.length) }));
  const debut = Date.parse(zone.dataset.debut);
  const fin = Date.parse(zone.dataset.fin);
  const largeur = zone.clientWidth || 600; // une unité du dessin = un pixel
  const droite = largeur - 10;
  const x = (date) => 50 + (droite - 50) * Math.min(Math.max((Date.parse(date) - debut) / (fin - debut), 0), 1);
  const y = (pourcentage) => 190 - pourcentage * 1.7;
  const svg = creerSvg("svg", { viewBox: "0 0 " + largeur + " 220", role: "img", "aria-label": "Évolution de l'avancement" });
  function ecrireTexte(px, py, texte, ancre) {
    const element = creerSvg("text", { x: px, y: py, "text-anchor": ancre });
    element.textContent = texte;
    svg.append(element);
  }
  [0, 50, 100].forEach((p) => {
    svg.append(creerSvg("line", { x1: 50, x2: droite, y1: y(p), y2: y(p), class: "grille" }));
    ecrireTexte(42, y(p) + 4, p + " %", "end");
  });
  ecrireTexte(50, 212, formaterDate(zone.dataset.debut), "start");
  ecrireTexte(droite, 212, formaterDate(zone.dataset.fin), "end");
  const points = [[50, y(0)], ...validees.map((e) => [x(e.date), y(e.pourcentage)])];
  const [dernierX, dernierY] = points.at(-1);
  // ce qui reste à faire, de la dernière étape validée jusqu'à la fin du stage
  svg.append(creerSvg("line", { x1: dernierX, y1: dernierY, x2: droite, y2: y(100), class: "reste" }));
  svg.append(creerSvg("circle", { cx: droite, cy: y(100), r: 5, class: "arrivee" }));
  if (validees.length > 0) {
    // courbe arrondie : chaque morceau part et arrive à l'horizontale
    const trace = points.slice(1).reduce((chemin, [px, py], i) => {
      const [avantX, avantY] = points[i];
      const milieu = (avantX + px) / 2;
      return chemin + "C" + [milieu, avantY, milieu, py, px, py].join(" ");
    }, "M50 " + y(0));
    svg.append(creerSvg("path", { d: trace + "V" + y(0) + "H50Z", class: "surface" }));
    svg.append(creerSvg("path", { d: trace, class: "trait", pathLength: 1 }));
    validees.forEach((e) => {
      const point = creerSvg("circle", { cx: x(e.date), cy: y(e.pourcentage), r: 6 });
      point.dataset.bulle = formaterDate(e.date) + " : " + e.pourcentage + " %, " + e.libelle;
      ajouterBulle(point);
      svg.append(point);
    });
  }
  zone.replaceChildren(svg, creer("ul", "legende", "", [
    creer("li", "", "", [creer("i", "legende-trait"), creer("span", "", "Étapes validées")]),
    creer("li", "", "", [creer("i", "legende-reste"), creer("span", "", "Reste à faire avant la soutenance")])
  ]));
}

document.querySelectorAll("[data-courbe]").forEach((zone) => {
  // la page CSR remplit data-courbe elle-même, après avoir lu le stage
  if (zone.dataset.courbe) {
    dessinerCourbe(zone).catch((e) => notifier(e.message, false));
  }
});

// ---------- actualisation ----------

// Une zone de la page s'écrit : <div data-graphique="cercle" data-source="statut"></div>
async function actualiserGraphiques() {
  // rien à dessiner dans un volet fermé
  const zones = [...document.querySelectorAll("[data-graphique]")].filter((z) => !z.closest("details:not([open])"));
  await Promise.all(zones.map(async (zone) => {
    const stats = await appelApi("GET", "/statistiques/" + zone.dataset.source);
    if (zone.dataset.graphique === "cercle") {
      dessinerCercle(zone, stats);
    } else {
      dessinerPoints(zone, stats);
    }
  }));
}

function actualiserSiVisible() {
  if (!document.hidden) {
    // en cas de coupure, on garde le dernier dessin et on réessaie au prochain passage
    actualiserGraphiques().catch((e) => console.warn(e.message));
  }
}

if (document.querySelector("[data-graphique]")) {
  actualiserSiVisible();
  setInterval(actualiserSiVisible, DELAI);
  document.addEventListener("visibilitychange", actualiserSiVisible);
  document.querySelectorAll("details").forEach((volet) => volet.addEventListener("toggle", actualiserSiVisible));
}
