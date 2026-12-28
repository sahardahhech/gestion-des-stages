import { useEffect, useRef, useState } from "react";
import { appelApi, executer } from "./outils.js";

const VIDE = { date: "", lieu: "", ordreDuJour: "", compteRendu: "" };

export default function Reunions({ stageId, reunions, recharger }) {
  const [saisie, setSaisie] = useState(null); // réunion du formulaire, null si le formulaire est fermé
  const [aSupprimer, setASupprimer] = useState(null);

  const enregistrer = async (evenement) => {
    evenement.preventDefault();
    const creation = !saisie.id;
    const reussi = await executer(async () => {
      await appelApi(creation ? "POST" : "PUT", "/reunions" + (creation ? "" : "/" + saisie.id), { ...saisie, stageId });
      await recharger();
    }, creation ? "Réunion enregistrée" : "Réunion modifiée");
    if (reussi) {
      setSaisie(null);
    }
  };

  const supprimer = async () => {
    const reunion = aSupprimer;
    setASupprimer(null);
    await executer(async () => {
      await appelApi("DELETE", "/reunions/" + reunion.id, {});
      await recharger();
    }, "Réunion supprimée");
  };

  // un seul écouteur pour tous les champs : « name » est le nom de la propriété
  const changer = (e) => setSaisie({ ...saisie, [e.target.name]: e.target.value });

  return (
    <section className="carte">
      <div className="carte-titre"><h2>Réunions</h2>
        {!saisie && <button className="btn btn-default btn-sm" type="button" onClick={() => setSaisie(VIDE)}>Nouvelle réunion</button>}</div>
      {saisie && (
        <form className="formulaire-react" onSubmit={enregistrer}>
          <label>Date et heure
            <input className="form-control" type="datetime-local" name="date" required value={saisie.date} onChange={changer} /></label>
          <label>Lieu
            <input className="form-control" name="lieu" required maxLength={100} value={saisie.lieu} onChange={changer} /></label>
          <label>Ordre du jour
            <textarea className="form-control" name="ordreDuJour" rows={2} required maxLength={500} value={saisie.ordreDuJour} onChange={changer} /></label>
          <label>Compte rendu (facultatif)
            <textarea className="form-control" name="compteRendu" rows={3} maxLength={2000} value={saisie.compteRendu} onChange={changer} /></label>
          <div className="entete-actions">
            <button className="btn btn-primary" type="submit">Enregistrer</button>
            <button className="btn btn-default" type="button" onClick={() => setSaisie(null)}>Annuler</button>
          </div>
        </form>
      )}
      {reunions.length === 0 && <p className="discret">Aucune réunion.</p>}
      <ul className="agenda">
        {reunions.map((r) => (
          <li key={r.id}>
            <time dateTime={r.date}><strong>{r.date.slice(8, 10)}</strong><span>{r.date.slice(5, 7)}/{r.date.slice(0, 4)}</span></time>
            <div><strong className="texte">{r.ordreDuJour}</strong>
              <small>{r.date.slice(11, 16)}, {r.lieu}</small>
              {r.compteRendu && <p className="texte">{r.compteRendu}</p>}</div>
            <div className="actions">
              <Icone nom="modifier" titre="Modifier"
                action={() => setSaisie({ ...r, date: r.date.slice(0, 16), compteRendu: r.compteRendu || "" })} />
              <Icone nom="supprimer" titre="Supprimer" classe="danger" action={() => setASupprimer(r)} />
            </div>
          </li>
        ))}
      </ul>
      {aSupprimer && <Confirmation texte="Supprimer cette réunion ?" oui={supprimer} non={() => setASupprimer(null)} />}
    </section>
  );
}

function Icone({ nom, titre, classe = "", action }) {
  return (
    <button className={"bouton-icone " + classe} type="button" aria-label={titre} title={titre} onClick={action}>
      <svg className="icone" aria-hidden="true"><use href={"../img/icones.svg#" + nom} /></svg>
    </button>
  );
}

function Confirmation({ texte, oui, non }) {
  const fenetre = useRef(null);
  useEffect(() => fenetre.current.showModal(), []);
  return (
    <dialog ref={fenetre} className="fenetre" onClose={non}>
      <p>{texte}</p>
      <div className="fenetre-actions">
        <button className="btn btn-default" type="button" onClick={non}>Annuler</button>
        <button className="btn btn-danger" type="button" onClick={oui}>Supprimer</button>
      </div>
    </dialog>
  );
}
