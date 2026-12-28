package spring.stages.metier;

import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.ResultatDTO;
import spring.stages.model.Etudiant;
import spring.stages.model.Personne;
import spring.stages.model.Stage;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class RechercheMetierImpl implements IRechercheMetier {

    private static final int NOMBRE_MAX = 50;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private IAccesMetier accesMetier;

    @Override
    public List<ResultatDTO> rechercher(String motCle) {
        String[] mots = simplifier(motCle).trim().split("\\s+");
        if (mots[0].isEmpty()) {
            return List.of();
        }
        // les mots trouvés dans le titre passent avant ceux trouvés dans le détail
        return donnees().stream().filter(r -> contient(r.getTitre() + " " + r.getDetail(), mots))
                .sorted(Comparator.comparing(r -> !contient(r.getTitre(), mots))).limit(NOMBRE_MAX).toList();
    }

    @Override
    public Optional<ResultatDTO> choisir(String motCle, List<ResultatDTO> resultats) {
        if (resultats.size() == 1) {
            return Optional.of(resultats.get(0));
        }
        // « Amine Gharbi » ou « gharbi amine »
        Set<String> mots = mots(motCle);
        List<ResultatDTO> exacts = resultats.stream().filter(r -> mots(r.getTitre()).equals(mots)).toList();
        return exacts.size() == 1 ? Optional.of(exacts.get(0)) : Optional.empty();
    }

    private Set<String> mots(String texte) {
        return new HashSet<>(List.of(simplifier(texte).trim().split("\\s+")));
    }

    private List<ResultatDTO> donnees() {
        if (accesMetier.estAdmin()) {
            return donneesAdministrateur();
        }
        Personne personne = accesMetier.personneCourante();
        if (personne instanceof Etudiant etudiant) {
            return donneesEtudiant(etudiant);
        }
        return donneesEnseignant(etudiantRepository.findByEncadrantIdOrderByNom(personne.getId()));
    }

    private List<ResultatDTO> donneesAdministrateur() {
        List<ResultatDTO> liste = new ArrayList<>();
        etudiantRepository.findAll().forEach(e -> liste.add(new ResultatDTO("Étudiant", e.getNomComplet(),
                detail(e), "/etudiants/fiche?id=" + e.getId())));
        enseignantRepository.findAll().forEach(e -> liste.add(new ResultatDTO("Enseignant", e.getNomComplet(),
                texte(e.getSpecialite(), e.getGrade()), "/enseignants/fiche?id=" + e.getId())));
        stageRepository.findAll().forEach(s -> liste.add(resultat(s)));
        entrepriseRepository.findAll().forEach(e -> liste.add(new ResultatDTO("Entreprise", e.getRaisonSociale(),
                texte(e.getSecteur(), e.getAdresse()), "/entreprises/fiche?id=" + e.getId())));
        return liste;
    }

    private List<ResultatDTO> donneesEnseignant(Collection<Etudiant> etudiants) {
        List<ResultatDTO> liste = new ArrayList<>();
        etudiants.forEach(e -> liste.add(new ResultatDTO("Étudiant", e.getNomComplet(), detail(e),
                "/csr/enseignant#" + e.getId())));
        etudiants.stream().map(Etudiant::getStage).filter(s -> s != null).forEach(s -> liste.add(resultat(s)));
        return liste;
    }

    // l'étudiant cherche dans son propre stage ; #... est la partie de la page à montrer
    private List<ResultatDTO> donneesEtudiant(Etudiant etudiant) {
        List<ResultatDTO> liste = new ArrayList<>();
        Stage stage = etudiant.getStage();
        if (stage == null) {
            return liste;
        }
        String page = "/suivi/mon-stage";
        liste.add(new ResultatDTO("Stage", stage.getSujet(), texte(stage.getEntreprise().getRaisonSociale(),
                etudiant.getEncadrant() == null ? null : etudiant.getEncadrant().getNomComplet()), page));
        stage.getEtapes().forEach(e -> liste.add(new ResultatDTO("Étape", e.getLibelle(),
                e.getStatut().getLibelle(), page + "#etapes")));
        stage.getReunions().forEach(r -> liste.add(new ResultatDTO("Réunion", r.getOrdreDuJour(),
                texte(r.getDate().format(DATE), r.getLieu()), page + "#reunions")));
        stage.getLivrables().forEach(l -> liste.add(new ResultatDTO("Livrable", l.getTitre(),
                texte(l.getDescription()), page + "#livrables")));
        stage.getObservations().forEach(o -> liste.add(new ResultatDTO(o.getType().getLibelle(), o.getContenu(),
                o.getDate().format(DATE), page + "#observations")));
        stage.getAvancements().forEach(a -> liste.add(new ResultatDTO("Avancement", a.getDescription(),
                a.getPourcentage() + " %, " + a.getDate().format(DATE), page + "#avancements")));
        return liste;
    }

    private ResultatDTO resultat(Stage s) {
        return new ResultatDTO("Stage", s.getSujet(), texte(s.getEtudiant().getNomComplet(),
                s.getEntreprise().getRaisonSociale(), s.getStatut().getLibelle()), "/suivi/stage?id=" + s.getId());
    }

    // on retrouve aussi un étudiant par sa spécialité, son sujet ou sa société
    private String detail(Etudiant e) {
        Stage s = e.getStage();
        return s == null ? texte(e.getFiliere(), "sans stage")
                : texte(e.getFiliere(), s.getSujet(), s.getEntreprise().getRaisonSociale());
    }

    private String texte(String... parties) {
        return String.join(", ", Arrays.stream(parties).filter(p -> p != null && !p.isBlank()).toList());
    }

    private boolean contient(String texte, String[] mots) {
        String simple = simplifier(texte);
        return Arrays.stream(mots).allMatch(simple::contains);
    }

    // "Télécom" devient "telecom"
    private String simplifier(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
