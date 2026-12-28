import { useState } from "react";
import { simplifier } from "./outils.js";

// valeur de l'étudiant pour chaque champ du filtre
const CRITERES = {
  nom: { libelle: "Nom", lire: (e) => e.prenom + " " + e.nom + " " + e.prenom },
  specialite: { libelle: "Spécialité", lire: (e) => e.filiere },
  sujet: { libelle: "Sujet du stage", lire: (e) => e.stage?.sujet },
  societe: { libelle: "Société", lire: (e) => e.stage?.entrepriseNom }
};

export default function ListeEtudiants({ etudiants, choisi }) {
  const [critere, setCritere] = useState("");
  const [motCle, setMotCle] = useState("");

  // la liste est filtrée à chaque lettre, sans appel au serveur
  const criteres = critere ? [CRITERES[critere]] : Object.values(CRITERES);
  const visibles = etudiants.filter((e) =>
    criteres.some((c) => simplifier(c.lire(e)).includes(simplifier(motCle))));

  return (
    <section className="carte">
      <h2>Mes étudiants</h2>
      <div className="filtre-react">
        <select className="form-control" aria-label="Chercher dans" value={critere}
          onChange={(e) => setCritere(e.target.value)}>
          <option value="">Filtrer par</option>
          {Object.entries(CRITERES).map(([cle, c]) => <option key={cle} value={cle}>{c.libelle}</option>)}
        </select>
        <input className="form-control" type="search" placeholder="Mot à chercher" aria-label="Mot à chercher"
          value={motCle} onChange={(e) => setMotCle(e.target.value)} />
      </div>
      <ul className="conversations">
        {visibles.map((e) => (
          <li key={e.id}>
            <a href={"#" + e.id} aria-current={e.id === choisi ? "true" : undefined}>
              <span className="avatar">{e.prenom[0] + e.nom[0]}</span>
              <span><strong>{e.prenom} {e.nom}</strong>
                <small>{e.filiere}</small>
                <small>{e.stage ? e.stage.sujet + ", " + e.stage.entrepriseNom : "Pas encore de stage"}</small></span>
            </a>
          </li>
        ))}
      </ul>
      {visibles.length === 0 && <p className="discret" role="status">Aucun résultat.</p>}
    </section>
  );
}
