package spring.stages.metier;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.StageDTO;
import spring.stages.exception.ConflitException;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutStage;
import spring.stages.model.TypeNotification;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class StageMetierImpl implements IStageMetier {

    private static final int TAILLE_PAGE = 6;

    // étapes créées automatiquement avec chaque stage (hypothèse H-7)
    private static final String[] ETAPES = { "Démarrage et cadrage", "Analyse et conception",
            "Réalisation", "Rédaction du rapport", "Préparation de la soutenance" };

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private IAccesMetier accesMetier;

    @Autowired
    private INotificationMetier notificationMetier;

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> rechercher(String critere, String motCle, int page) {
        return stageRepository.rechercher(critere, FiltreRecherche.motif(motCle),
                PageRequest.of(Math.max(page, 0), TAILLE_PAGE, Sort.by("sujet", "id")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> lister() {
        return stageRepository.findAll(Sort.by("sujet", "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerEnCours() {
        return stageRepository.findByStatutOrderByDateFin(StatutStage.EN_COURS);
    }

    @Override
    @Transactional(readOnly = true)
    public Stage consulter(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable"));
    }

    @Override
    public Stage creer(Stage stage) {
        verifierDates(stage);
        Etudiant etudiant = trouverEtudiant(stage.getEtudiant());
        Entreprise entreprise = trouverEntreprise(stage.getEntreprise());
        if (stageRepository.existsByEtudiantId(etudiant.getId())) {
            throw new ConflitException("etudiant.id", "Cet étudiant a déjà un stage");
        }
        // un nouveau stage est toujours « en attente »
        Stage nouveau = new Stage(stage.getSujet(), stage.getDescription(), stage.getDateDebut(),
                stage.getDateFin(), StatutStage.EN_ATTENTE, etudiant, entreprise);
        ajouterEtapesParDefaut(nouveau);
        Stage enregistre = stageRepository.save(nouveau);
        notificationMetier.notifierEtudiant(enregistre, TypeNotification.STAGE,
                "Un stage vous est attribué : " + enregistre.getSujet());
        notificationMetier.notifierEncadrant(enregistre, TypeNotification.STAGE,
                "Nouveau stage à suivre pour " + etudiant.getNomComplet());
        return enregistre;
    }

    @Override
    public Stage modifier(Stage stage) {
        Stage existant = consulter(stage.getId());
        verifierDates(stage);
        Etudiant choisi = stage.getEtudiant();
        if (choisi != null && choisi.getId() != null
                && !choisi.getId().equals(existant.getEtudiant().getId())) {
            throw new DonneeInvalideException("etudiant.id", "L'étudiant d'un stage ne peut pas être changé");
        }
        Entreprise entreprise = trouverEntreprise(stage.getEntreprise());
        existant.setSujet(stage.getSujet());
        existant.setDescription(stage.getDescription());
        boolean datesChangees = !stage.getDateDebut().equals(existant.getDateDebut())
                || !stage.getDateFin().equals(existant.getDateFin());
        existant.setDateDebut(stage.getDateDebut());
        existant.setDateFin(stage.getDateFin());
        if (datesChangees) {
            recalculerEcheances(existant);
        }
        if (stage.getStatut() != null && stage.getStatut() != existant.getStatut()) {
            existant.setStatut(stage.getStatut());
            String statut = stage.getStatut().getLibelle().toLowerCase();
            notificationMetier.notifierEtudiant(existant, TypeNotification.STAGE,
                    "Votre stage est maintenant : " + statut);
            notificationMetier.notifierEncadrant(existant, TypeNotification.STAGE,
                    "Le stage de " + existant.getEtudiant().getNomComplet() + " est maintenant : " + statut);
        }
        existant.setEntreprise(entreprise);
        return existant;
    }

    @Override
    public void supprimer(Long id) {
        Stage existant = consulter(id);
        // couper le lien côté étudiant avant la suppression
        existant.getEtudiant().setStage(null);
        stageRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Stage monStage() {
        return stageRepository.findByEtudiantId(accesMetier.etudiantCourant().getId()).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Stage consulterAvecControle(Long id) {
        Stage stage = consulter(id);
        accesMetier.verifierLecture(stage);
        return stage;
    }

    @Override
    @Transactional(readOnly = true)
    public StageDTO monStageDTO() {
        Stage stage = monStage();
        if (stage == null) {
            throw new RessourceIntrouvableException("Aucun stage ne vous est encore attribué");
        }
        return toDTO(stage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StageDTO> mesStagesDTO() {
        return etudiantRepository.findByEncadrantIdOrderByNom(accesMetier.enseignantCourant().getId()).stream()
                .map(Etudiant::getStage).filter(stage -> stage != null).map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StageDTO consulterAvecControleDTO(Long id) {
        return toDTO(consulterAvecControle(id));
    }

    private void verifierDates(Stage stage) {
        if (!stage.getDateFin().isAfter(stage.getDateDebut())) {
            throw new DonneeInvalideException("dateFin", "La date de fin doit suivre la date de début");
        }
    }

    private Etudiant trouverEtudiant(Etudiant choisi) {
        if (choisi == null || choisi.getId() == null) {
            throw new DonneeInvalideException("etudiant.id", "L'étudiant est obligatoire");
        }
        return etudiantRepository.findById(choisi.getId())
                .orElseThrow(() -> new DonneeInvalideException("etudiant.id", "Étudiant inconnu"));
    }

    private Entreprise trouverEntreprise(Entreprise choisie) {
        if (choisie == null || choisie.getId() == null) {
            throw new DonneeInvalideException("entreprise.id", "L'entreprise est obligatoire");
        }
        return entrepriseRepository.findById(choisie.getId())
                .orElseThrow(() -> new DonneeInvalideException("entreprise.id", "Entreprise inconnue"));
    }

    private void ajouterEtapesParDefaut(Stage stage) {
        for (int i = 1; i <= ETAPES.length; i++) {
            stage.getEtapes().add(new Etape(ETAPES[i - 1], i, echeance(stage, i, ETAPES.length), stage));
        }
    }

    // une étape déjà validée garde son échéance
    private void recalculerEcheances(Stage stage) {
        int nombre = stage.getEtapes().size();
        for (Etape etape : stage.getEtapes()) {
            if (etape.getStatut() == StatutEtape.EN_ATTENTE) {
                etape.setEcheance(echeance(stage, etape.getOrdre(), nombre));
            }
        }
    }

    // les échéances sont réparties entre le début et la fin du stage
    private LocalDate echeance(Stage stage, int ordre, int nombre) {
        long duree = ChronoUnit.DAYS.between(stage.getDateDebut(), stage.getDateFin());
        return stage.getDateDebut().plusDays(duree * ordre / nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StageDTO> listerDTO() {
        return lister().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StageDTO consulterDTO(Long id) {
        return toDTO(consulter(id));
    }

    @Override
    public StageDTO creerDTO(StageDTO dto) {
        return toDTO(creer(toEntite(dto)));
    }

    @Override
    public StageDTO modifierDTO(Long id, StageDTO dto) {
        Stage saisi = toEntite(dto);
        saisi.setId(id);
        return toDTO(modifier(saisi));
    }

    // ----- conversions entité / DTO

    private StageDTO toDTO(Stage e) {
        StageDTO dto = new StageDTO();
        dto.setId(e.getId());
        dto.setSujet(e.getSujet());
        dto.setDescription(e.getDescription());
        dto.setDateDebut(e.getDateDebut());
        dto.setDateFin(e.getDateFin());
        dto.setStatut(e.getStatut());
        dto.setEtudiantId(e.getEtudiant().getId());
        dto.setEtudiantNom(e.getEtudiant().getNomComplet());
        dto.setEntrepriseId(e.getEntreprise().getId());
        dto.setEntrepriseNom(e.getEntreprise().getRaisonSociale());
        if (e.getEtudiant().getEncadrant() != null) {
            dto.setEncadrantNom(e.getEtudiant().getEncadrant().getNomComplet());
        }
        return dto;
    }

    private Stage toEntite(StageDTO dto) {
        Stage e = new Stage();
        e.setSujet(dto.getSujet());
        e.setDescription(dto.getDescription());
        e.setDateDebut(dto.getDateDebut());
        e.setDateFin(dto.getDateFin());
        e.setStatut(dto.getStatut());
        Etudiant etudiant = new Etudiant();
        etudiant.setId(dto.getEtudiantId());
        e.setEtudiant(etudiant);
        Entreprise entreprise = new Entreprise();
        entreprise.setId(dto.getEntrepriseId());
        e.setEntreprise(entreprise);
        return e;
    }
}
