// Pages d'accueil et de suivi : le stage choisi dans la liste et le calendrier.
// La liste est faite par le serveur ; sans JavaScript, ses liens ouvrent la page de suivi.

const zoneDetail = document.querySelector("[data-detail]");
const zoneCalendrier = document.querySelector("[data-calendrier]");

// ---------- stage choisi ----------

const liensStages = zoneDetail ? [...document.querySelectorAll(".liste-stages [data-stage]")] : [];

function fermerDetail() {
  zoneDetail.hidden = true;
  liensStages.forEach((lien) => lien.removeAttribute("aria-current"));
}

async function afficherDetail(lien) {
  const url = "/stages/" + lien.dataset.stage;
  liensStages.forEach((autre) => autre.removeAttribute("aria-current"));
  lien.setAttribute("aria-current", "true");
  const [stage, etapes, avancements] = await Promise.all(
      [url, url + "/etapes", url + "/avancements"].map((adresse) => appelApi("GET", adresse)));
  if (!lien.hasAttribute("aria-current")) {
    return; // un autre stage a été choisi pendant le chargement
  }
  const courbe = creer("div", "courbe");
  courbe.dataset.courbe = stage.id;
  courbe.dataset.debut = stage.dateDebut;
  courbe.dataset.fin = stage.dateFin;
  const ouvrir = creer("a", "btn btn-default", "Ouvrir le suivi");
  ouvrir.href = lien.href;
  const restants = Number(lien.dataset.restants);
  zoneDetail.replaceChildren(
      creer("div", "carte-titre", "", [creer("h2", "", stage.sujet),
        creer("div", "entete-actions", "", [ouvrir, creerBouton("btn btn-default", ["Fermer"], fermerDetail)])]),
      creer("p", "discret", stage.etudiantNom + " chez " + stage.entrepriseNom
          + (stage.encadrantNom ? ", avec " + stage.encadrantNom : "")),
      creer("div", "grand-chiffre", "", [
        // le plus récent avancement est le premier de la liste
        creer("strong", "", (avancements.length > 0 ? avancements[0].pourcentage : 0) + " %"),
        creer("small", "", "du travail réalisé, " + (restants > 0 ? restants + " jours restants" : "période terminée"))]),
      courbe,
      creer("ol", "frise", "", etapes.map((e) => creer("li", e.statut, "", [
        creer("strong", "", e.libelle),
        creer("small", "", e.dateValidation ? "Validée le " + formaterDate(e.dateValidation)
            : e.echeance ? "Pour le " + formaterDate(e.echeance) : "")]))));
  zoneDetail.hidden = false;
  await dessinerCourbe(courbe);
  zoneDetail.scrollIntoView({ block: "nearest" });
}

liensStages.forEach((lien) => lien.addEventListener("click", (e) => {
  // Ctrl + clic garde son rôle habituel : ouvrir le lien dans un nouvel onglet
  if (!e.ctrlKey && !e.metaKey) {
    e.preventDefault();
    afficherDetail(lien).catch((erreur) => notifier(erreur.message, false));
  }
}));

// ---------- calendrier ----------

// <div data-calendrier="3"></div> : dates du stage 3. « en-cours » : stages en cours de l'utilisateur.
// Avec la classe grand-calendrier, chaque case montre aussi le nom des événements.

const NOMS_EVENEMENTS = { debut: "Début", etape: "Étape", reunion: "Réunion", fin: "Fin du stage" };
let evenements = []; // EvenementDTO : { jour: "2026-12-25", type, titre, detail, lien }
let jourChoisi = null;
let moisAffiche = dateDuJour().slice(0, 7); // "2026-12"

function changerMois(ecart) {
  const [annee, mois] = moisAffiche.split("-").map(Number);
  moisAffiche = ecart === 0 ? dateDuJour().slice(0, 7)
      : new Date(Date.UTC(annee, mois - 1 + ecart, 1)).toISOString().slice(0, 7);
  jourChoisi = null;
  afficherCalendrier();
}

function creerJour(numero) {
  const jour = moisAffiche + "-" + String(numero).padStart(2, "0");
  const duJour = evenements.filter((e) => e.jour === jour);
  const contenu = [creer("span", "numero", String(numero)),
    ...duJour.slice(0, 2).map((e) => creer("span", "evenement " + e.type, "", [
      creer("strong", "", e.titre), creer("small", "", e.detail)]))];
  if (duJour.length > 2) {
    contenu.push(creer("small", "autres", "+ " + (duJour.length - 2)));
  }
  const bouton = creerBouton(duJour.length > 0 ? duJour[0].type : "", contenu, () => {
    jourChoisi = jourChoisi === jour ? null : jour;
    afficherCalendrier();
  });
  bouton.disabled = duJour.length === 0;
  bouton.setAttribute("aria-pressed", jour === jourChoisi);
  bouton.setAttribute("aria-label", formaterDate(jour) + (duJour.length > 0 ? ", " + duJour.length + " événement(s)" : ""));
  if (jour === dateDuJour()) {
    bouton.classList.add("aujourdhui");
  }
  return bouton;
}

function creerDate(e) {
  const lien = creer("a", "", "", [creer("strong", "", e.titre), creer("small", "", e.detail)]);
  lien.href = RACINE + e.lien.slice(1);
  return creer("li", e.type, "", [creer("time", "", formaterDate(e.jour).slice(0, 5)), lien]);
}

function afficherCalendrier() {
  const [annee, mois] = moisAffiche.split("-").map(Number);
  const premier = new Date(Date.UTC(annee, mois - 1, 1));
  const vides = (premier.getUTCDay() + 6) % 7; // la semaine commence le lundi
  const nombre = new Date(Date.UTC(annee, mois, 0)).getUTCDate();
  const titre = premier.toLocaleDateString("fr-FR", { month: "long", year: "numeric", timeZone: "UTC" });
  const precedent = creerBouton("bouton-icone precedent", [creerIcone("voir")], () => changerMois(-1));
  precedent.setAttribute("aria-label", "Mois précédent");
  const suivant = creerBouton("bouton-icone", [creerIcone("voir")], () => changerMois(1));
  suivant.setAttribute("aria-label", "Mois suivant");
  const aujourdhui = creerBouton("btn btn-default btn-sm", ["Aujourd'hui"], () => changerMois(0));
  aujourdhui.hidden = moisAffiche === dateDuJour().slice(0, 7);

  // sous le mois : les dates du jour choisi, sinon les trois prochaines
  const visibles = jourChoisi ? evenements.filter((e) => e.jour === jourChoisi)
      : evenements.filter((e) => e.jour >= dateDuJour()).slice(0, 3);
  zoneCalendrier.replaceChildren(
      creer("div", "carte-titre", "", [creer("h2", "", titre),
        creer("div", "navigation-mois", "", [aujourdhui, precedent, suivant])]),
      creer("div", "calendrier", "", [
        ...["Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"].map((nom) => creer("small", "", nom)),
        ...Array.from({ length: vides }, () => creer("span")),
        ...Array.from({ length: nombre }, (_, i) => creerJour(i + 1))]),
      creer("ul", "legende types-dates", "", Object.entries(NOMS_EVENEMENTS).map(([type, nom]) =>
          creer("li", "", "", [creer("i", type), creer("span", "", nom)]))),
      creer("h3", "", jourChoisi ? "Le " + formaterDate(jourChoisi) : "Prochaines dates"),
      visibles.length > 0 ? creer("ul", "dates", "", visibles.map(creerDate))
          : creer("p", "discret", "Aucune date à venir."));
}

if (zoneCalendrier) {
  const choix = zoneCalendrier.dataset.calendrier;
  appelApi("GET", "/evenements" + (choix === "en-cours" ? "" : "?stageId=" + choix)).then((liste) => {
    evenements = liste;
    afficherCalendrier();
  }).catch((e) => notifier(e.message, false));
}
