package spring.stages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;

/**
 * Accès aux entreprises.
 */
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    // recherche paginée par raison sociale
    Page<Entreprise> findByRaisonSocialeContainingIgnoreCase(String motCle, Pageable pageable);
}
