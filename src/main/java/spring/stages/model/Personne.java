package spring.stages.model;

import java.io.Serializable;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToOne;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Classe mère des étudiants et des enseignants.
 * Stratégie JOINED : une table par classe, reliées par la même clé primaire.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "TYPE_PERSONNE")
public abstract class Personne implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50, message = "50 caractères au maximum")
    @Column(length = 50)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50, message = "50 caractères au maximum")
    @Column(length = 50)
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Adresse email invalide")
    @Size(max = 100, message = "100 caractères au maximum")
    @Column(length = 100, unique = true)
    private String email;

    // le compte est créé et supprimé avec la personne
    @Valid
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    private User user;

    public Personne() {
        super();
    }

    public Personne(String nom, String prenom, String email, User user) {
        super();
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    /** Nom affiché dans les listes et les pages. */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return "Personne [id=" + id
                + ", nom=" + nom
                + ", prenom=" + prenom
                + ", email=" + email + "]";
    }
}
