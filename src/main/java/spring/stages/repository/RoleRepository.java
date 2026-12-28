package spring.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Role;

/**
 * Accès aux rôles (clé : le nom du rôle).
 */
public interface RoleRepository extends JpaRepository<Role, String> {
}
