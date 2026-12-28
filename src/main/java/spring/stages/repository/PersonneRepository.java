package spring.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Personne;

/**
 * Accès commun aux étudiants et aux enseignants.
 */
public interface PersonneRepository extends JpaRepository<Personne, Long> {

    // l'email est unique pour toutes les personnes
    Optional<Personne> findByEmailIgnoreCase(String email);

    // personne correspondant au compte connecté
    Optional<Personne> findByUserUsername(String username);
}
