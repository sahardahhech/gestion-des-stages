package spring.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Stage;
import spring.stages.model.StatutStage;

/**
 * Accès aux stages et aux comptages pour les statistiques.
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    // Recherche paginée. critere : sujet, societe ou etudiant ; vide = partout.
    @Query("select s from Stage s join s.entreprise n join s.etudiant e where "
            + "(:critere in ('', 'sujet') and lower(s.sujet) like :motif escape '!') "
            + "or (:critere in ('', 'societe') and lower(n.raisonSociale) like :motif escape '!') "
            + "or (:critere in ('', 'etudiant') "
            + "and lower(concat(e.prenom, ' ', e.nom, ' ', e.prenom)) like :motif escape '!')")
    Page<Stage> rechercher(@Param("critere") String critere, @Param("motif") String motif, Pageable pageable);

    List<Stage> findByStatutOrderByDateFin(StatutStage statut);

    Optional<Stage> findByEtudiantId(Long etudiantId);

    boolean existsByEtudiantId(Long etudiantId);

    long countByStatut(StatutStage statut);

    long countByEntrepriseId(Long entrepriseId);

    // stages dont l'étudiant n'a pas encore d'encadrant
    long countByEtudiantEncadrantIsNullAndStatut(StatutStage statut);

    // chaque ligne : [raison sociale, en attente, en cours, terminés], entreprises sans stage comprises
    @Query("select e.raisonSociale, "
            + "count(case when s.statut = spring.stages.model.StatutStage.EN_ATTENTE then 1 end), "
            + "count(case when s.statut = spring.stages.model.StatutStage.EN_COURS then 1 end), "
            + "count(case when s.statut = spring.stages.model.StatutStage.TERMINE then 1 end) "
            + "from Entreprise e left join e.stages s "
            + "group by e.id, e.raisonSociale order by count(s) desc, e.raisonSociale")
    List<Object[]> compterParEntreprise();

    // chaque ligne : [prénom, nom, en attente, en cours, terminés]
    @Query("select n.prenom, n.nom, "
            + "count(case when s.statut = spring.stages.model.StatutStage.EN_ATTENTE then 1 end), "
            + "count(case when s.statut = spring.stages.model.StatutStage.EN_COURS then 1 end), "
            + "count(case when s.statut = spring.stages.model.StatutStage.TERMINE then 1 end) "
            + "from Enseignant n left join n.etudiants e left join e.stage s "
            + "group by n.id, n.prenom, n.nom order by count(s) desc, n.nom")
    List<Object[]> compterParEnseignant();
}
