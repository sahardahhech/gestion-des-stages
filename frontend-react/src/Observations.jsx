import { useState } from "react";
import { appelApi, executer, formaterDate, TYPES } from "./outils.js";

export default function Observations({ stageId, observations, recharger }) {
  const [type, setType] = useState("OBSERVATION");
  const [contenu, setContenu] = useState("");
  const [enCours, setEnCours] = useState(false);

  const ajouter = async (evenement) => {
    evenement.preventDefault();
    setEnCours(true);
    const reussi = await executer(async () => {
      await appelApi("POST", "/observations", { stageId, type, contenu });
      await recharger();
    }, TYPES[type] + " ajoutée");
    if (reussi) {
      setContenu("");
    }
    setEnCours(false);
  };

  return (
    <section className="carte">
      <h2>Observations</h2>
      <form className="formulaire-react" onSubmit={ajouter}>
        <label>Type
          <select className="form-control" value={type} onChange={(e) => setType(e.target.value)}>
            {Object.entries(TYPES).map(([cle, libelle]) => <option key={cle} value={cle}>{libelle}</option>)}
          </select></label>
        <label>Texte
          <textarea className="form-control" rows={3} required maxLength={1000} value={contenu}
            onChange={(e) => setContenu(e.target.value)} /></label>
        <div className="entete-actions"><button className="btn btn-primary" type="submit" disabled={enCours}>Ajouter</button></div>
      </form>
      {/* React affiche le texte sans l'interpréter comme du HTML */}
      {observations.map((o) => (
        <div key={o.id} className={"remarque " + o.type}>
          <p className="texte">{o.contenu}</p>
          <small>{TYPES[o.type]}, le {formaterDate(o.date)}</small>
        </div>
      ))}
      {observations.length === 0 && <p className="discret">Aucune observation.</p>}
    </section>
  );
}
