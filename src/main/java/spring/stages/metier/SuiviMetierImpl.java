package spring.stages.metier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.AvancementDTO;
import spring.stages.dto.EtapeDTO;
import spring.stages.dto.EvenementDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Avancement;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutStage;
import spring.stages.model.TypeNotification;
import spring.stages.repository.AvancementRepository;
import spring.stages.repository.EtapeRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.LivrableRepository;
import spring.stages.repository.ObservationRepository;
import spring.stages.repository.ReunionRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class SuiviMetierImpl implements ISuiviMetier {

    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtapeRepository etapeRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private ReunionRepository reunionRepository;

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private AvancementRepository avancementRepository;

    @Autowired
    private LivrableRepository livrableRepository;

    @Autowired
    private IAccesMetier accesMetier;

    @Autowired
    private INotificationMetier notificationMetier;

    // ----- lecture

    @Override
    @Transactional(readOnly = true)
    public List<Etape> etapes(Long stageId) {
        accesMetier.verifierLecture(trouverStage(stageId));
        return etapeRepository.findByStageIdOrderByOrdre(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reunion> reunions(Long stageId) {
        accesMetier.verifierLecture(trouverStage(stageId));
        return reunionRepository.findByStageIdOrderByDateDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> observations(Long stageId) {
        accesMetier.verifierLecture(trouverStage(stageId));
        return observationRepository.findByStageIdOrderByDateDescIdDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Avancement> avancements(Long stageId) {
        accesMetier.verifierLecture(trouverStage(stageId));
        return avancementRepository.findByStageIdOrderByDateDescIdDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> livrables(Long stageId) {
        accesMetier.verifierLecture(trouverStage(stageId));
        return livrableRepository.findByStageIdOrderByDateDepotDescIdDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reunion> prochainesReunionsEncadrant() {
        return reunionRepository.findByStageEtudiantEncadrantIdAndDateAfterOrderByDate(
                accesMetier.enseignantCourant().getId(), LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reunion> prochainesReunionsEtudiant() {
        return reunionRepository.findByStageEtudiantIdAndDateAfterOrderByDate(
                accesMetier.etudiantCourant().getId(), LocalDateTime.now());
    }

    // ----- calendrier

    @Override
    @Transactional(readOnly = true)
    public List<EvenementDTO> evenements(Long stageId) {
        return stagesDuCalendrier(stageId).stream().flatMap(stage -> evenements(stage).stream())
                .sorted(Comparator.comparing(EvenementDTO::getJour)).toList();
    }

    private List<Stage> stagesDuCalendrier(Long stageId) {
        if (stageId != null) {
            Stage stage = trouverStage(stageId);
            accesMetier.verifierLecture(stage);
            return List.of(stage);
        }
        if (accesMetier.estAdmin()) {
            return stageRepository.findByStatutOrderByDateFin(StatutStage.EN_COURS);
        }
        if (accesMetier.personneCourante() instanceof Etudiant etudiant) {
            // l'étudiant voit aussi les dates de son stage avant qu'il commence
            return etudiant.getStage() == null ? List.of() : List.of(etudiant.getStage());
        }
        return etudiantRepository.findByEncadrantIdOrderByNom(accesMetier.enseignantCourant().getId()).stream()
                .map(Etudiant::getStage).filter(s -> s != null && s.getStatut() == StatutStage.EN_COURS).toList();
    }

    private List<EvenementDTO> evenements(Stage stage) {
        // l'étudiant connaît son nom : on lui montre plutôt la société
        String nom = stage.getEtudiant().getUser().getUsername().equals(accesMetier.usernameCourant())
                ? stage.getEntreprise().getRaisonSociale() : stage.getEtudiant().getNomComplet();
        String lien = "/suivi/stage?id=" + stage.getId();
        List<EvenementDTO> liste = new ArrayList<>();
        liste.add(new EvenementDTO(stage.getDateDebut(), "debut", "Début du stage", nom, lien));
        liste.add(new EvenementDTO(stage.getDateFin(), "fin", "Fin du stage", nom, lien));
        stage.getEtapes().stream().filter(e -> e.getEcheance() != null)
                .forEach(e -> liste.add(new EvenementDTO(e.getEcheance(), "etape",
                        e.getLibelle() + (e.getStatut() == StatutEtape.VALIDEE ? " (validée)" : ""), nom, lien)));
        stage.getReunions().forEach(r -> liste.add(new EvenementDTO(r.getDate().toLocalDate(), "reunion",
                "Réunion à " + r.getDate().format(DateTimeFormatter.ofPattern("HH:mm")) + ", " + r.getLieu(), nom,
                lien)));
        return liste;
    }

    // ----- actions de l'encadrant

    @Override
    public Etape validerEtape(Long etapeId) {
        Etape etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Étape introuvable"));
        accesMetier.verifierEncadrant(etape.getStage());
        // valider deux fois ne change pas la première date de validation
        if (etape.getStatut() != StatutEtape.VALIDEE) {
            etape.setStatut(StatutEtape.VALIDEE);
            etape.setDateValidation(LocalDate.now());
            Stage stage = etape.getStage();
            notificationMetier.notifierEtudiant(stage, TypeNotification.ETAPE,
                    "Étape validée : " + etape.getLibelle());
            if (stage.getEtapes().stream().allMatch(e -> e.getStatut() == StatutEtape.VALIDEE)) {
                notificationMetier.notifierAdministrateurs(stage, TypeNotification.ETAPE,
                        stage.getEtudiant().getNomComplet() + " : toutes les étapes du stage sont validées");
            }
        }
        return etape;
    }

    @Override
    @Transactional(readOnly = true)
    public Reunion consulterReunion(Long id) {
        Reunion reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion introuvable"));
        accesMetier.verifierEncadrant(reunion.getStage());
        return reunion;
    }

    @Override
    public Reunion creerReunion(Long stageId, Reunion reunion) {
        Stage stage = trouverStage(stageId);
        accesMetier.verifierEncadrant(stage);
        Reunion nouvelle = reunionRepository.save(new Reunion(reunion.getDate(), reunion.getLieu(),
                reunion.getOrdreDuJour(), reunion.getCompteRendu(), stage));
        notificationMetier.notifierEtudiant(stage, TypeNotification.REUNION,
                "Nouvelle réunion le " + quand(nouvelle));
        return nouvelle;
    }

    @Override
    public Reunion modifierReunion(Reunion reunion) {
        Reunion existante = consulterReunion(reunion.getId());
        boolean deplacee = !reunion.getDate().equals(existante.getDate())
                || !reunion.getLieu().equals(existante.getLieu());
        existante.setDate(reunion.getDate());
        existante.setLieu(reunion.getLieu());
        existante.setOrdreDuJour(reunion.getOrdreDuJour());
        existante.setCompteRendu(reunion.getCompteRendu());
        if (deplacee) {
            notificationMetier.notifierEtudiant(existante.getStage(), TypeNotification.REUNION,
                    "Réunion modifiée : elle aura lieu le " + quand(existante));
        }
        return existante;
    }

    @Override
    public Long supprimerReunion(Long id) {
        Reunion existante = consulterReunion(id);
        Stage stage = existante.getStage();
        // orphanRemoval : retirer la réunion de la collection la supprime de la base
        stage.getReunions().remove(existante);
        // une réunion passée qu'on supprime n'intéresse plus l'étudiant
        if (existante.getDate().isAfter(LocalDateTime.now())) {
            notificationMetier.notifierEtudiant(stage, TypeNotification.REUNION,
                    "Réunion annulée : " + quand(existante));
        }
        return stage.getId();
    }

    @Override
    public Observation ajouterObservation(Long stageId, Observation observation) {
        Stage stage = trouverStage(stageId);
        accesMetier.verifierEncadrant(stage);
        Observation nouvelle = observationRepository.save(new Observation(observation.getType(),
                observation.getContenu(), LocalDate.now(), stage));
        notificationMetier.notifierEtudiant(stage, TypeNotification.OBSERVATION,
                nouvelle.getType().getLibelle() + " de votre encadrant : " + nouvelle.getContenu());
        return nouvelle;
    }

    private String quand(Reunion reunion) {
        return reunion.getDate().format(DATE_HEURE) + ", " + reunion.getLieu();
    }

    // ----- actions de l'étudiant connecté

    @Override
    public Avancement ajouterAvancement(Avancement avancement) {
        Stage stage = stageDeLEtudiant();
        Avancement nouveau = avancementRepository.save(new Avancement(avancement.getDate(),
                avancement.getDescription(), avancement.getPourcentage(), stage));
        notificationMetier.notifierEncadrant(stage, TypeNotification.AVANCEMENT,
                stage.getEtudiant().getNomComplet() + " a déclaré " + nouveau.getPourcentage() + " % d'avancement");
        return nouveau;
    }

    @Override
    public Livrable deposerLivrable(Livrable livrable) {
        Stage stage = stageDeLEtudiant();
        Livrable nouveau = livrableRepository.save(new Livrable(livrable.getTitre(), livrable.getDescription(),
                livrable.getLien(), LocalDate.now(), stage));
        notificationMetier.notifierEncadrant(stage, TypeNotification.LIVRABLE,
                stage.getEtudiant().getNomComplet() + " a déposé un livrable : " + nouveau.getTitre());
        return nouveau;
    }

    private Stage trouverStage(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable"));
    }

    // le stage vient du compte connecté, jamais d'un identifiant envoyé par le navigateur
    private Stage stageDeLEtudiant() {
        return stageRepository.findByEtudiantId(accesMetier.etudiantCourant().getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun stage ne vous est encore attribué"));
    }

    // ----- API REST

    @Override
    @Transactional(readOnly = true)
    public List<EtapeDTO> etapesDTO(Long stageId) {
        return etapes(stageId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionDTO> reunionsDTO(Long stageId) {
        return reunions(stageId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObservationDTO> observationsDTO(Long stageId) {
        return observations(stageId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvancementDTO> avancementsDTO(Long stageId) {
        return avancements(stageId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivrableDTO> livrablesDTO(Long stageId) {
        return livrables(stageId).stream().map(this::toDTO).toList();
    }

    @Override
    public EtapeDTO validerEtapeDTO(Long etapeId) {
        return toDTO(validerEtape(etapeId));
    }

    @Override
    public ReunionDTO creerReunionDTO(ReunionDTO dto) {
        return toDTO(creerReunion(dto.getStageId(), toEntite(dto)));
    }

    @Override
    public ReunionDTO modifierReunionDTO(Long id, ReunionDTO dto) {
        Reunion saisie = toEntite(dto);
        saisie.setId(id);
        Long stageId = consulterReunion(id).getStage().getId();
        if (!stageId.equals(dto.getStageId())) {
            throw new DonneeInvalideException("stageId", "Le stage d'une réunion ne peut pas être changé");
        }
        return toDTO(modifierReunion(saisie));
    }

    @Override
    public ObservationDTO ajouterObservationDTO(ObservationDTO dto) {
        Observation o = new Observation(dto.getType(), dto.getContenu(), null, null);
        return toDTO(ajouterObservation(dto.getStageId(), o));
    }

    @Override
    public AvancementDTO ajouterAvancementDTO(AvancementDTO dto) {
        return toDTO(ajouterAvancement(
                new Avancement(dto.getDate(), dto.getDescription(), dto.getPourcentage(), null)));
    }

    @Override
    public LivrableDTO deposerLivrableDTO(LivrableDTO dto) {
        return toDTO(deposerLivrable(
                new Livrable(dto.getTitre(), dto.getDescription(), dto.getLien(), null, null)));
    }

    // ----- conversions entité / DTO

    private Reunion toEntite(ReunionDTO dto) {
        return new Reunion(dto.getDate(), dto.getLieu(), dto.getOrdreDuJour(), dto.getCompteRendu(), null);
    }

    private EtapeDTO toDTO(Etape e) {
        EtapeDTO dto = new EtapeDTO();
        dto.setId(e.getId());
        dto.setLibelle(e.getLibelle());
        dto.setOrdre(e.getOrdre());
        dto.setEcheance(e.getEcheance());
        dto.setStatut(e.getStatut());
        dto.setDateValidation(e.getDateValidation());
        return dto;
    }

    private ReunionDTO toDTO(Reunion e) {
        ReunionDTO dto = new ReunionDTO();
        dto.setId(e.getId());
        dto.setDate(e.getDate());
        dto.setLieu(e.getLieu());
        dto.setOrdreDuJour(e.getOrdreDuJour());
        dto.setCompteRendu(e.getCompteRendu());
        dto.setStageId(e.getStage().getId());
        return dto;
    }

    private ObservationDTO toDTO(Observation e) {
        ObservationDTO dto = new ObservationDTO();
        dto.setId(e.getId());
        dto.setType(e.getType());
        dto.setContenu(e.getContenu());
        dto.setDate(e.getDate());
        dto.setStageId(e.getStage().getId());
        return dto;
    }

    private AvancementDTO toDTO(Avancement e) {
        AvancementDTO dto = new AvancementDTO();
        dto.setId(e.getId());
        dto.setDate(e.getDate());
        dto.setDescription(e.getDescription());
        dto.setPourcentage(e.getPourcentage());
        return dto;
    }

    private LivrableDTO toDTO(Livrable e) {
        LivrableDTO dto = new LivrableDTO();
        dto.setId(e.getId());
        dto.setTitre(e.getTitre());
        dto.setDescription(e.getDescription());
        dto.setLien(e.getLien());
        dto.setDateDepot(e.getDateDepot());
        return dto;
    }
}
