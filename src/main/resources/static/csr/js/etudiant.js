// Espace étudiant : stage, observations, avancements et livrables.

const STATUTS = { EN_ATTENTE: "En attente", EN_COURS: "En cours", TERMINE: "Terminé" };
const TYPES = { OBSERVATION: "Observation", RECOMMANDATION: "Recommandation" };
let stageId;

async function chargerStage() {
  const stage = await appelApi("GET", "/mon-stage");
  stageId = stage.id;
  const courbe = document.getElementById("courbe");
  courbe.dataset.courbe = stage.id;
  courbe.dataset.debut = stage.dateDebut;
  courbe.dataset.fin = stage.dateFin;
  ecrire("sujet", stage.sujet);
  ecrire("resume", stage.entrepriseNom + ", du " + formaterDate(stage.dateDebut) + " au "
      + formaterDate(stage.dateFin) + ". Encadrant : " + (stage.encadrantNom || "non affecté"));
  ecrire("statut", STATUTS[stage.statut]);
  document.getElementById("statut").classList.add(stage.statut);
  ecrire("description", stage.description);
  document.getElementById("espace").hidden = false;
  await Promise.all([chargerObservations(), chargerAvancements(), chargerLivrables()]);
}

async function chargerObservations() {
  const liste = await appelApi("GET", "/stages/" + stageId + "/observations");
  remplir("observations", liste.map((o) => creer("div", "remarque " + o.type, "", [
    creer("p", "texte", o.contenu),
    creer("small", "", TYPES[o.type] + ", le " + formaterDate(o.date))
  ])), "Aucune observation.");
}

async function chargerAvancements() {
  const liste = await appelApi("GET", "/stages/" + stageId + "/avancements");
  // le plus récent est le premier de la liste
  const dernier = liste.length > 0 ? liste[0].pourcentage : 0;
  ecrire("pourcentage", dernier + " %");
  remplir("avancements", liste.map((a) => creer("div", "avance", "", [
    creer("div", "", "", [creer("p", "texte", a.description), creer("small", "", formaterDate(a.date))]),
    creer("strong", "", a.pourcentage + " %")
  ])), "Aucun avancement déclaré.");
  await dessinerCourbe(document.getElementById("courbe"));
}

async function chargerLivrables() {
  const liste = await appelApi("GET", "/stages/" + stageId + "/livrables");
  remplir("livrables", liste.map(creerLivrable), "Aucun livrable déposé.");
}

// le serveur n'accepte que des liens http(s)
function creerLivrable(livrable) {
  const lien = creer("a", "livrable", "", [creer("span", "", "", [
    creer("strong", "", livrable.titre),
    creer("small", "texte", livrable.description),
    creer("small", "", "Déposé le " + formaterDate(livrable.dateDepot))
  ])]);
  lien.href = livrable.lien;
  lien.target = "_blank";
  lien.rel = "noopener noreferrer";
  return lien;
}

function valeur(id) {
  return document.getElementById(id).value;
}

// Envoie un formulaire sans recharger la page, puis met à jour la liste concernée.
function brancherFormulaire(id, url, lireDonnees, recharger, message) {
  const formulaire = document.getElementById(id);
  formulaire.addEventListener("submit", async (evenement) => {
    evenement.preventDefault();
    const bouton = formulaire.querySelector("button");
    bouton.disabled = true;
    try {
      await appelApi("POST", url, lireDonnees());
      formulaire.reset();
      document.getElementById("avDate").value = dateDuJour();
      await recharger();
      notifier(message, true);
    } catch (e) {
      notifier(e.message, false);
    } finally {
      bouton.disabled = false;
    }
  });
}

brancherFormulaire("formAvancement", "/mon-stage/avancements", () => ({
  date: valeur("avDate"),
  description: valeur("avDescription"),
  pourcentage: Number(valeur("avPourcentage"))
}), chargerAvancements, "Avancement enregistré");

brancherFormulaire("formLivrable", "/mon-stage/livrables", () => ({
  titre: valeur("liTitre"),
  description: valeur("liDescription"),
  lien: valeur("liLien")
}), chargerLivrables, "Livrable déposé");

document.getElementById("avDate").value = dateDuJour();
chargerStage().catch((e) => notifier(e.message, false));
