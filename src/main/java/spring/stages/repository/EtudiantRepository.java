package spring.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Etudiant;

/**
 * Accès aux étudiants.
 */
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // Recherche paginée. critere : nom, specialite, sujet ou societe ; vide = partout.
    // left join : un étudiant sans stage reste dans la liste. Le motif est préparé par FiltreRecherche.
    @Query("select e from Etudiant e left join e.stage s left join s.entreprise n where "
            + "(:critere in ('', 'nom') and lower(concat(e.prenom, ' ', e.nom, ' ', e.prenom)) like :motif escape '!') "
            + "or (:critere in ('', 'specialite') and lower(e.filiere) like :motif escape '!') "
            + "or (:critere in ('', 'sujet') and lower(s.sujet) like :motif escape '!') "
            + "or (:critere in ('', 'societe') and lower(n.raisonSociale) like :motif escape '!')")
    Page<Etudiant> rechercher(@Param("critere") String critere, @Param("motif") String motif, Pageable pageable);

    Optional<Etudiant> findByNumeroInscriptionIgnoreCase(String numeroInscription);

    // étudiant correspondant au compte connecté
    Optional<Etudiant> findByUserUsername(String username);

    // étudiants affectés à un enseignant
    List<Etudiant> findByEncadrantIdOrderByNom(Long encadrantId);

    long countByEncadrantId(Long encadrantId);

    long countByEncadrantIsNull();

    // étudiants qui n'ont pas encore de stage
    @Query("select e from Etudiant e where not exists "
            + "(select s from Stage s where s.etudiant = e) order by e.nom, e.prenom")
    List<Etudiant> findSansStage();
}
