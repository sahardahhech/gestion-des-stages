package spring.stages.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Rôle d'un utilisateur : ADMIN, ENSEIGNANT ou ETUDIANT (table role).
 */
@Entity
public class Role implements Serializable {

    @Id
    @Column(length = 20)
    private String role;

    @Column(length = 100)
    private String description;

    public Role() {
        super();
    }

    public Role(String role, String description) {
        super();
        this.role = role;
        this.description = description;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Role [role=" + role
                + ", description=" + description + "]";
    }
}
