import { useEffect, useState } from "react";
import Colonne from "./Colonne.jsx";
import Graphiques from "./Graphiques.jsx";
import { appelApi, executer, notifier, simplifier, STATUTS } from "../outils.js";

// Page de l'administrateur : changer le statut d'un stage en le glissant dans une autre colonne.
export default function AppAdmin() {
  const [stages, setStages] = useState(null); // null pendant le chargement
  const [motCle, setMotCle] = useState("");
  const [version, setVersion] = useState(0); // augmente après chaque changement, pour redessiner les graphiques

  useEffect(() => {
    appelApi("GET", "/stages").then(setStages).catch((erreur) => notifier(erreur.message, false));
  }, []);

  const remplacer = (id, statut) =>
    setStages((liste) => liste.map((s) => (s.id === id ? { ...s, statut } : s)));

  const changerStatut = async (id, statut) => {
    const stage = stages.find((s) => s.id === id);
    if (!stage || stage.statut === statut) {
      return;
    }
    remplacer(id, statut); // la fiche change de colonne tout de suite
    const reussi = await executer(async () => {
      // on relit le stage pour ne modifier que son statut
      const actuel = await appelApi("GET", "/stages/" + id);
      await appelApi("PUT", "/stages/" + id, { ...actuel, statut });
    }, "« " + stage.sujet + " » : " + STATUTS[statut].toLowerCase());
    if (reussi) {
      setVersion((v) => v + 1);
    } else {
      remplacer(id, stage.statut);
    }
  };

  if (stages === null) {
    return <p className="discret" role="status">Chargement…</p>;
  }
  const visibles = stages.filter((s) =>
    simplifier([s.sujet, s.etudiantNom, s.entrepriseNom].join(" ")).includes(simplifier(motCle)));
  return (
    <>
      <header className="entete">
        <div><h1>Statuts des stages</h1>
          <p>Glissez un stage dans une autre colonne, ou choisissez son statut dans la liste.</p></div>
        <input className="form-control filtre-stages" type="search" placeholder="Sujet, étudiant ou société"
          aria-label="Filtrer les stages" value={motCle} onChange={(e) => setMotCle(e.target.value)} />
      </header>
      <div className="colonnes">
        {Object.keys(STATUTS).map((statut) => (
          <Colonne key={statut} statut={statut} stages={visibles.filter((s) => s.statut === statut)}
            changerStatut={changerStatut} />
        ))}
      </div>
      <Graphiques version={version} />
    </>
  );
}
