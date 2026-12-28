package spring.stages.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Compte de connexion (table users). Le nom d'utilisateur est la clé primaire,
 * comme dans l'atelier Spring Security.
 */
@Entity
@Table(name = "users")
public class User implements Serializable {

    @Id
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Entre 3 et 50 caractères")
    @Column(length = 50)
    private String username;

    // mot de passe haché en BCrypt (60 caractères)
    @Column(length = 100, nullable = false)
    private String password;

    // un compte désactivé ne peut plus se connecter
    private boolean actived = true;

    @ManyToMany
    @JoinTable(name = "USERS_ROLES")
    private Collection<Role> roles = new ArrayList<>();

    public User() {
        super();
    }

    public User(String username, String password, boolean actived, Collection<Role> roles) {
        super();
        this.username = username;
        this.password = password;
        this.actived = actived;
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActived() {
        return actived;
    }

    public void setActived(boolean actived) {
        this.actived = actived;
    }

    public Collection<Role> getRoles() {
        return roles;
    }

    public void setRoles(Collection<Role> roles) {
        this.roles = roles;
    }

    @Override
    public String toString() {
        return "User [username=" + username
                + ", actived=" + actived + "]";
    }
}
