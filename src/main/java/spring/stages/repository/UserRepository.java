package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.User;

/**
 * Accès aux comptes (clé : le nom d'utilisateur).
 */
public interface UserRepository extends JpaRepository<User, String> {

    // comptes qui ont un rôle, par exemple ADMIN
    List<User> findByRolesRole(String role);
}
