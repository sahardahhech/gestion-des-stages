import { useEffect, useState } from "react";
import ListeEtudiants from "./ListeEtudiants.jsx";
import DetailStage from "./DetailStage.jsx";
import { appelApi, notifier } from "./outils.js";

// identifiant de l'étudiant choisi, écrit dans l'adresse : /csr/enseignant#3
const lireChoix = () => Number(window.location.hash.slice(1)) || null;

export default function App() {
  const [etudiants, setEtudiants] = useState(null); // null pendant le chargement
  const [choix, setChoix] = useState(lireChoix);

  // une seule fois, à l'ouverture de la page
  useEffect(() => {
    Promise.all([appelApi("GET", "/mes-etudiants"), appelApi("GET", "/mes-stages")])
      .then(([liste, stages]) => setEtudiants(
        liste.map((e) => ({ ...e, stage: stages.find((s) => s.etudiantId === e.id) }))))
      .catch((erreur) => notifier(erreur.message, false));
  }, []);

  // le bouton « Précédent » du navigateur revient à l'étudiant précédent
  useEffect(() => {
    const changer = () => setChoix(lireChoix());
    window.addEventListener("hashchange", changer);
    return () => window.removeEventListener("hashchange", changer);
  }, []);

  if (etudiants === null) {
    return <p className="discret" role="status">Chargement…</p>;
  }
  const etudiant = etudiants.find((e) => e.id === choix) || etudiants.find((e) => e.stage) || etudiants[0];
  return (
    <>
      <header className="entete"><div><h1>Mon espace</h1>
        <p className="discret">Suivez vos étudiants sans changer de page.</p></div></header>
      {!etudiant
        ? <section className="carte"><p className="discret">Aucun étudiant ne vous est affecté pour le moment.</p></section>
        : (
          <div className="espace-react">
            <ListeEtudiants etudiants={etudiants} choisi={etudiant.id} />
            {/* key : le détail repart de zéro quand on change d'étudiant */}
            <DetailStage key={etudiant.id} etudiant={etudiant} />
          </div>
        )}
    </>
  );
}
