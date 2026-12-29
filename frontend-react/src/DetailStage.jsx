import { useEffect, useRef, useState } from "react";
import Etapes from "./Etapes.jsx";
import Reunions from "./Reunions.jsx";
import Observations from "./Observations.jsx";
import { appelApi, dessinerCourbe, formaterDate, notifier, STATUTS } from "./outils.js";

const PARTIES = ["etapes", "reunions", "observations", "livrables"];

export default function DetailStage({ etudiant }) {
  const stage = etudiant.stage;
  const [suivi, setSuivi] = useState(null); // { etapes: [...], reunions: [...], ... }

  // relit une partie du suivi après une modification
  const recharger = async (partie) => {
    const liste = await appelApi("GET", "/stages/" + stage.id + "/" + partie);
    setSuivi((ancien) => ({ ...ancien, [partie]: liste }));
  };

  useEffect(() => {
    if (stage) {
      Promise.all(PARTIES.map((partie) => appelApi("GET", "/stages/" + stage.id + "/" + partie)))
        .then((listes) => setSuivi(Object.fromEntries(PARTIES.map((partie, i) => [partie, listes[i]]))))
        .catch((erreur) => notifier(erreur.message, false));
    }
  }, [stage]);

  if (!stage) {
    return (
      <section className="carte"><h2>{etudiant.prenom} {etudiant.nom}</h2>
        <p className="discret">Cet étudiant n'a pas encore de stage. L'administration doit d'abord le créer.</p></section>
    );
  }
  if (!suivi) {
    return <section className="carte"><p className="discret" role="status">Chargement…</p></section>;
  }
  // même calcul que le serveur, refait ici quand l'enseignant valide une étape
  const validees = suivi.etapes.filter((e) => e.statut === "VALIDEE").length;
  const pourcentage = suivi.etapes.length === 0 ? 0 : Math.floor(validees * 100 / suivi.etapes.length);
  return (
    <div>
      <section className="carte">
        <div className="presentation">
          <div>
            <span className={"pastille " + stage.statut}>{STATUTS[stage.statut]}</span>
            <h1>{stage.sujet}</h1>
            <p>{stage.etudiantNom} chez {stage.entrepriseNom}, du {formaterDate(stage.dateDebut)} au {formaterDate(stage.dateFin)}</p>
            <div className="entete-actions">
              <a className="btn btn-default" href={"../messages/index?conversation=stage-" + stage.id}>Écrire à l'étudiant</a>
            </div>
          </div>
          <div className="grand-chiffre"><strong>{pourcentage} %</strong>
            <small>du travail réalisé</small></div>
        </div>
        <Courbe stage={stage} etapes={suivi.etapes} />
        <Etapes etapes={suivi.etapes} recharger={() => recharger("etapes")} />
      </section>
      <div className="deux-colonnes">
        <Reunions stageId={stage.id} reunions={suivi.reunions} recharger={() => recharger("reunions")} />
        <Observations stageId={stage.id} observations={suivi.observations} recharger={() => recharger("observations")} />
      </div>
      <section className="carte">
        <h2>Livrables</h2>
        {suivi.livrables.length === 0 && <p className="discret">Aucun livrable déposé.</p>}
        {suivi.livrables.map((l) => (
          <a key={l.id} className="livrable" href={l.lien} target="_blank" rel="noopener noreferrer">
            <span><strong>{l.titre}</strong><small className="texte">{l.description}</small>
              <small>Déposé le {formaterDate(l.dateDepot)}</small></span>
          </a>
        ))}
      </section>
    </div>
  );
}

// Courbe d'avancement dessinée par graphiques.js dans un élément que React ne modifie pas.
function Courbe({ stage, etapes }) {
  const zone = useRef(null);
  useEffect(() => {
    dessinerCourbe(zone.current).catch((erreur) => notifier(erreur.message, false));
  }, [stage, etapes]);
  return <div ref={zone} className="courbe" data-courbe={stage.id} data-debut={stage.dateDebut} data-fin={stage.dateFin} />;
}
