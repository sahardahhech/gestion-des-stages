package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etape;

/**
 * Accès aux étapes d'un stage.
 */
public interface EtapeRepository extends JpaRepository<Etape, Long> {

    List<Etape> findByStageIdOrderByOrdre(Long stageId);
}
