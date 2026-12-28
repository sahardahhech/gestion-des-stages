// Messagerie : envoi sans recharger la page et arrivée des nouveaux messages toutes les 4 secondes.
// Sans JavaScript, le formulaire est envoyé au serveur et la page se recharge.

const fil = document.querySelector("[data-fil]");

if (fil) {
  const url = "/messages/" + fil.dataset.fil;
  const bulles = fil.querySelector(".bulles");
  const formulaire = fil.querySelector(".ecrire");

  const allerEnBas = () => { bulles.scrollTop = bulles.scrollHeight; };

  const ajouterMessage = (m) => {
    if (bulles.querySelector("[data-id='" + m.id + "']")) {
      return false; // déjà affiché
    }
    const [annee, mois, jour] = m.date.slice(0, 10).split("-");
    const element = creer("li", m.deMoi ? "moi" : "", "", [
      creer("p", "texte", m.contenu),
      creer("small", "", m.auteurNom + ", " + jour + "/" + mois + "/" + annee + " " + m.date.slice(11, 16))]);
    element.dataset.id = m.id;
    bulles.append(element);
    fil.querySelector("[data-vide]").hidden = true;
    allerEnBas();
    return true;
  };

  const actualiserFil = async () => {
    const messages = await appelApi("GET", url);
    const nouveaux = messages.filter(ajouterMessage);
    if (nouveaux.some((m) => !m.deMoi)) {
      await appelApi("PUT", url + "/lecture", {});
      await actualiserNombres();
    }
  };

  // nombre de messages non lus et dernier message des autres conversations
  const actualiserListe = async () => {
    const conversations = await appelApi("GET", "/messages");
    // nouvelle conversation : la page est relue pour l'ajouter à la liste, sauf si un message est en cours d'écriture
    if (conversations.some((c) => !document.querySelector("[data-conversation='" + c.cle + "']"))
        && !(formulaire && formulaire.querySelector("textarea").value)) {
      window.location.reload();
      return;
    }
    conversations.forEach((c) => {
      const lien = document.querySelector("[data-conversation='" + c.cle + "']");
      if (lien) {
        lien.querySelector("small").textContent = c.dernierMessage || c.sujet;
        afficherNombre(lien.querySelector(".compteur"), c.cle === fil.dataset.fil ? 0 : c.nonLus);
      }
    });
  };

  if (formulaire) {
    const saisie = formulaire.querySelector("textarea");
    formulaire.addEventListener("submit", async (e) => {
      e.preventDefault();
      const bouton = formulaire.querySelector("button");
      if (bouton.disabled || !saisie.value.trim()) {
        return;
      }
      bouton.disabled = true;
      try {
        ajouterMessage(await appelApi("POST", url, { contenu: saisie.value }));
        saisie.value = "";
        await actualiserListe();
      } catch (erreur) {
        notifier(erreur.message, false);
      } finally {
        bouton.disabled = false;
        saisie.focus();
      }
    });
    // Entrée envoie, Maj + Entrée va à la ligne
    saisie.addEventListener("keydown", (e) => {
      if (e.key === "Enter" && !e.shiftKey && !e.isComposing) {
        e.preventDefault();
        formulaire.requestSubmit();
      }
    });
  }

  allerEnBas();
  setInterval(() => {
    if (!document.hidden) {
      Promise.all([actualiserFil(), actualiserListe()]).catch((e) => console.warn(e.message));
    }
  }, 4000);
}
