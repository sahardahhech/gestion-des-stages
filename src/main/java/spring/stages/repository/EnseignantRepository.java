package spring.stages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Enseignant;

/**
 * Accès aux enseignants.
 */
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    // recherche paginée par nom
    Page<Enseignant> findByNomContainingIgnoreCase(String motCle, Pageable pageable);

    // enseignant correspondant au compte connecté
    Optional<Enseignant> findByUserUsername(String username);
}
