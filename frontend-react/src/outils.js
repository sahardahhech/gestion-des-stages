// Fonctions déjà écrites pour les autres pages CSR, dans static/csr/js/app.js et static/js/graphiques.js.
export const appelApi = window.appelApi; // appel REST avec la session et le jeton CSRF
export const notifier = window.notifier; // message en bas de l'écran
export const formaterDate = window.formaterDate;
export const dessinerCourbe = window.dessinerCourbe;
export const actualiserGraphiques = window.actualiserGraphiques;

export const STATUTS = { EN_ATTENTE: "En attente", EN_COURS: "En cours", TERMINE: "Terminé" };
export const TYPES = { OBSERVATION: "Observation", RECOMMANDATION: "Recommandation" };

// Lance une action, puis annonce le résultat. Retourne true si elle a réussi.
export async function executer(action, message) {
  try {
    await action();
    notifier(message, true);
    return true;
  } catch (erreur) {
    notifier(erreur.message, false);
    return false;
  }
}

// "Génie " devient "genie" : la recherche ignore les majuscules et les accents
export function simplifier(texte) {
  return (texte || "").normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase().trim();
}
