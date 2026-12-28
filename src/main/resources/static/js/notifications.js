// Cloche de la barre du haut et nombre de messages non lus. Les nombres sont redemandés toutes les 15 secondes.

const DELAI_NOTIFICATIONS = 15000;
const NOMS_TYPES = { MESSAGE: "Message", REUNION: "Réunion", OBSERVATION: "Observation", ETAPE: "Étape",
  AVANCEMENT: "Avancement", LIVRABLE: "Livrable", STAGE: "Stage", INFORMATION: "Information" };
const zoneCompte = document.querySelector(".compte");
let nombreConnu = null; // pour annoncer seulement ce qui arrive après l'ouverture de la page

// "2026-12-26T14:30:12" devient "26/12 à 14:30"
function formaterMoment(date) {
  return formaterDate(date.slice(0, 10)).slice(0, 5) + " à " + date.slice(11, 16);
}

const nombreCloche = creer("b", "compteur");
nombreCloche.hidden = true;
const cloche = creerBouton("bouton-icone cloche", [creerIcone("cloche"), nombreCloche], () => basculerPanneau());
cloche.setAttribute("aria-label", "Notifications");
cloche.setAttribute("aria-expanded", "false");
cloche.title = "Notifications";

const panneau = creer("div", "panneau-notifications");
panneau.hidden = true;

async function ouvrirNotification(notification) {
  if (!notification.lue) {
    await appelApi("PUT", "/notifications/" + notification.id + "/lecture", {});
  }
  window.location.href = RACINE + notification.lien.slice(1);
}

async function remplirPanneau() {
  const liste = await appelApi("GET", "/notifications");
  const creerLien = (texte, adresse) => {
    const lien = creer("a", "", texte);
    lien.href = RACINE + adresse;
    return lien;
  };
  const toutLire = creerBouton("btn btn-default btn-sm", ["Tout marquer comme lu"], async () => {
    await appelApi("PUT", "/notifications/lecture", {});
    await Promise.all([remplirPanneau(), actualiserNombres()]);
  });
  toutLire.hidden = liste.every((n) => n.lue);
  panneau.replaceChildren(
      creer("div", "carte-titre", "", [creer("h2", "", "Notifications"),
        creerLien("Envoyer", "notifications/form"), creerLien("Tout voir", "notifications/index")]),
      liste.length === 0 ? creer("p", "discret", "Aucune notification pour le moment.")
          : creer("ul", "notifications-liste", "", liste.slice(0, 6).map((n) => creer("li", "", "", [
            creerBouton(n.type + (n.lue ? "" : " non-lue"), [creer("span", "", "", [
              creer("strong", "", n.texte), creer("small", "", NOMS_TYPES[n.type] + ", " + formaterMoment(n.date))])],
                () => ouvrirNotification(n).catch((e) => notifier(e.message, false)))]))),
      toutLire);
}

function basculerPanneau() {
  panneau.hidden = !panneau.hidden;
  cloche.setAttribute("aria-expanded", String(!panneau.hidden));
  if (!panneau.hidden) {
    remplirPanneau().catch((e) => notifier(e.message, false));
  }
}

function afficherNombre(element, nombre) {
  element.textContent = nombre > 99 ? "99+" : nombre;
  element.hidden = nombre === 0;
}

async function actualiserNombres() {
  const nombres = await appelApi("GET", "/notifications/nombre");
  afficherNombre(nombreCloche, nombres.notifications);
  cloche.setAttribute("aria-label", "Notifications, " + nombres.notifications + " non lue(s)");
  const lienMessages = document.querySelector(".menu a[href*='messages/index']");
  if (lienMessages) {
    if (!lienMessages.querySelector(".compteur")) {
      lienMessages.append(creer("b", "compteur"));
    }
    afficherNombre(lienMessages.querySelector(".compteur"), nombres.messages);
  }
  if (nombreConnu !== null && nombres.notifications > nombreConnu) {
    const [derniere] = await appelApi("GET", "/notifications");
    notifier(derniere.texte, true);
    if (!panneau.hidden) {
      await remplirPanneau();
    }
  }
  nombreConnu = nombres.notifications;
}

function actualiserNombresSiVisible() {
  if (!document.hidden) {
    // en cas de coupure, on réessaie au prochain passage
    actualiserNombres().catch((e) => console.warn(e.message));
  }
}

if (zoneCompte) {
  zoneCompte.prepend(cloche);
  zoneCompte.append(panneau);
  actualiserNombresSiVisible();
  setInterval(actualiserNombresSiVisible, DELAI_NOTIFICATIONS);
  document.addEventListener("visibilitychange", actualiserNombresSiVisible);
  // un clic ailleurs ou la touche Échap ferme le panneau
  document.addEventListener("click", (e) => {
    // composedPath : le bouton cliqué peut avoir déjà été remplacé
    if (!panneau.hidden && !e.composedPath().includes(panneau) && !cloche.contains(e.target)) {
      basculerPanneau();
    }
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && !panneau.hidden) {
      basculerPanneau();
      cloche.focus();
    }
  });
}
