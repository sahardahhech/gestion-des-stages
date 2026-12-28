package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Avancement;

/**
 * Accès aux avancements d'un stage.
 */
public interface AvancementRepository extends JpaRepository<Avancement, Long> {

    List<Avancement> findByStageIdOrderByDateDescIdDesc(Long stageId);
}
