package spring.stages.metier;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.dto.StageDTO;
import spring.stages.model.Stage;

/**
 * Traitements sur les stages (déclarer le QUOI).
 */
public interface IStageMetier {

    // ----- utilisés par les pages Thymeleaf (entités)

    // critere : champ du filtre, vide pour chercher dans tous les champs
    Page<Stage> rechercher(String critere, String motCle, int page);

    List<Stage> lister();

    // le premier est celui qui finit le plus tôt
    List<Stage> listerEnCours();

    Stage consulter(Long id);

    Stage creer(Stage stage);

    Stage modifier(Stage stage);

    void supprimer(Long id);

    // stage de l'étudiant connecté, null s'il n'en a pas encore
    Stage monStage();

    // stage visible par l'utilisateur connecté, sinon AccesRefuseException
    Stage consulterAvecControle(Long id);

    // ----- utilisés par l'API REST (DTO)

    List<StageDTO> listerDTO();

    StageDTO consulterDTO(Long id);

    StageDTO creerDTO(StageDTO dto);

    StageDTO modifierDTO(Long id, StageDTO dto);

    StageDTO monStageDTO();

    // stages des étudiants affectés à l'enseignant connecté
    List<StageDTO> mesStagesDTO();

    StageDTO consulterAvecControleDTO(Long id);
}
