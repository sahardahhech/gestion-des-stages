import { useEffect } from "react";
import { actualiserGraphiques, notifier } from "../outils.js";

// Les dessins sont faits par static/js/graphiques.js, dans des éléments que React ne modifie pas.
export default function Graphiques({ version }) {
  useEffect(() => {
    actualiserGraphiques().catch((erreur) => notifier(erreur.message, false));
  }, [version]);

  return (
    <>
      <section className="carte">
        <h2>Stages par statut</h2>
        <div className="cercle" data-graphique="cercle" data-source="statut" />
      </section>
      <div className="deux-colonnes">
        <section className="carte">
          <h2>Stages par entreprise</h2>
          <div data-graphique="points" data-source="entreprise" />
        </section>
        <section className="carte">
          <h2>Stages par enseignant encadrant</h2>
          <div data-graphique="points" data-source="enseignant" />
        </section>
      </div>
    </>
  );
}
