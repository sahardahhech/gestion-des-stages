import { useState } from "react";
import { appelApi, executer, formaterDate } from "./outils.js";

export default function Etapes({ etapes, recharger }) {
  const [enCours, setEnCours] = useState(false); // évite un double clic

  const valider = async (etape) => {
    setEnCours(true);
    await executer(async () => {
      await appelApi("PUT", "/etapes/" + etape.id + "/validation", {});
      await recharger();
    }, "Étape validée");
    setEnCours(false);
  };

  return (
    <ol className="frise">
      {etapes.map((e) => (
        <li key={e.id} className={e.statut}>
          <strong>{e.libelle}</strong>
          <small>{e.statut === "VALIDEE" ? "Validée le " + formaterDate(e.dateValidation) : "Pour le " + formaterDate(e.echeance)}</small>
          {e.statut !== "VALIDEE" && (
            <button className="btn btn-default btn-sm" type="button" disabled={enCours}
              aria-label={"Valider l'étape " + e.libelle} onClick={() => valider(e)}>Valider</button>
          )}
        </li>
      ))}
    </ol>
  );
}
