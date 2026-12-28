package spring.stages.metier;

import java.util.List;

import spring.stages.dto.AvancementDTO;
import spring.stages.dto.EtapeDTO;
import spring.stages.dto.EvenementDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.model.Avancement;
import spring.stages.model.Etape;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;

/**
 * Suivi d'un stage. Chaque méthode vérifie les droits de l'utilisateur connecté.
 */
public interface ISuiviMetier {

    // ----- lecture : administrateur, encadrant ou étudiant concerné

    List<Etape> etapes(Long stageId);

    List<Reunion> reunions(Long stageId);

    List<Observation> observations(Long stageId);

    List<Avancement> avancements(Long stageId);

    List<Livrable> livrables(Long stageId);

    // réunions à venir de l'enseignant connecté, puis de l'étudiant connecté

    List<Reunion> prochainesReunionsEncadrant();

    // Dates importantes. Sans identifiant : stages en cours de l'utilisateur (tous pour l'administrateur).
    List<EvenementDTO> evenements(Long stageId);

    List<Reunion> prochainesReunionsEtudiant();

    // ----- actions de l'encadrant

    Etape validerEtape(Long etapeId);

    Reunion consulterReunion(Long id);

    Reunion creerReunion(Long stageId, Reunion reunion);

    Reunion modifierReunion(Reunion reunion);

    // retourne l'identifiant du stage, pour revenir à sa page
    Long supprimerReunion(Long id);

    Observation ajouterObservation(Long stageId, Observation observation);

    // ----- actions de l'étudiant connecté, sur son propre stage

    Avancement ajouterAvancement(Avancement avancement);

    Livrable deposerLivrable(Livrable livrable);

    // ----- utilisés par l'API REST (DTO)

    List<EtapeDTO> etapesDTO(Long stageId);

    List<ReunionDTO> reunionsDTO(Long stageId);

    List<ObservationDTO> observationsDTO(Long stageId);

    List<AvancementDTO> avancementsDTO(Long stageId);

    List<LivrableDTO> livrablesDTO(Long stageId);

    EtapeDTO validerEtapeDTO(Long etapeId);

    ReunionDTO creerReunionDTO(ReunionDTO dto);

    ReunionDTO modifierReunionDTO(Long id, ReunionDTO dto);

    ObservationDTO ajouterObservationDTO(ObservationDTO dto);

    AvancementDTO ajouterAvancementDTO(AvancementDTO dto);

    LivrableDTO deposerLivrableDTO(LivrableDTO dto);
}
