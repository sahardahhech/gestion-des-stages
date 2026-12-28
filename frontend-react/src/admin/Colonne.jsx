import { useState } from "react";
import { STATUTS } from "../outils.js";

export default function Colonne({ statut, stages, changerStatut }) {
  const [survol, setSurvol] = useState(false);

  const deposer = (e) => {
    e.preventDefault();
    setSurvol(false);
    changerStatut(Number(e.dataTransfer.getData("text/plain")), statut);
  };

  return (
    <section className={"colonne" + (survol ? " survol" : "")}
      onDragOver={(e) => { e.preventDefault(); setSurvol(true); }} // annulé pour autoriser le dépôt
      onDragLeave={() => setSurvol(false)} onDrop={deposer}>
      <h3><span className={"pastille " + statut}>{STATUTS[statut]}</span><strong>{stages.length}</strong></h3>
      <div className="colonne-fiches">
        {stages.map((stage) => <FicheStage key={stage.id} stage={stage} changerStatut={changerStatut} />)}
        {stages.length === 0 && <p className="discret">Aucun stage ici</p>}
      </div>
    </section>
  );
}

function FicheStage({ stage, changerStatut }) {
  const [deplace, setDeplace] = useState(false);
  return (
    <article className={"fiche-stage" + (deplace ? " deplace" : "")} draggable
      onDragStart={(e) => { e.dataTransfer.setData("text/plain", stage.id); setDeplace(true); }}
      onDragEnd={() => setDeplace(false)}>
      <strong><a href={"../suivi/stage?id=" + stage.id}>{stage.sujet}</a></strong>
      <small>{stage.etudiantNom}, {stage.entrepriseNom}</small>
      {/* la liste déroulante fait la même chose au clavier et sur téléphone */}
      <select className="form-control" aria-label={"Statut du stage " + stage.sujet} value={stage.statut}
        onChange={(e) => changerStatut(stage.id, e.target.value)}>
        {Object.entries(STATUTS).map(([code, nom]) => <option key={code} value={code}>{nom}</option>)}
      </select>
    </article>
  );
}
