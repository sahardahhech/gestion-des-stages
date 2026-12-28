package spring.stages.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Reunion;

/**
 * Accès aux réunions d'un stage.
 */
public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageIdOrderByDateDesc(Long stageId);

    // réunions à venir, pour les tableaux de bord
    List<Reunion> findByStageEtudiantEncadrantIdAndDateAfterOrderByDate(Long encadrantId, LocalDateTime date);

    List<Reunion> findByStageEtudiantIdAndDateAfterOrderByDate(Long etudiantId, LocalDateTime date);
}
