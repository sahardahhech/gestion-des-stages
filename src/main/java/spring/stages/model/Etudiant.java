package spring.stages.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Étudiant stagiaire.
 */
@Entity
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Personne {

    @NotBlank(message = "Le numéro d'inscription est obligatoire")
    @Size(max = 30, message = "30 caractères au maximum")
    @Column(length = 30, unique = true)
    private String numeroInscription;

    @NotBlank(message = "La filière est obligatoire")
    @Size(max = 80, message = "80 caractères au maximum")
    @Column(length = 80)
    private String filiere;

    @NotBlank(message = "Le niveau est obligatoire")
    @Size(max = 30, message = "30 caractères au maximum")
    @Column(length = 30)
    private String niveau;

    // enseignant affecté par l'administrateur (facultatif)
    @ManyToOne
    private Enseignant encadrant;

    // supprimer un étudiant supprime son stage
    @OneToOne(mappedBy = "etudiant", cascade = CascadeType.REMOVE)
    private Stage stage;

    public Etudiant() {
        super();
    }

    public Etudiant(String nom, String prenom, String email, User user, String numeroInscription,
            String filiere, String niveau, Enseignant encadrant) {
        super(nom, prenom, email, user);
        this.numeroInscription = numeroInscription;
        this.filiere = filiere;
        this.niveau = niveau;
        this.encadrant = encadrant;
    }

    public String getNumeroInscription() {
        return numeroInscription;
    }

    public void setNumeroInscription(String numeroInscription) {
        this.numeroInscription = numeroInscription;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public Enseignant getEncadrant() {
        return encadrant;
    }

    public void setEncadrant(Enseignant encadrant) {
        this.encadrant = encadrant;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Etudiant [id=" + getId()
                + ", nom=" + getNom()
                + ", prenom=" + getPrenom()
                + ", numeroInscription=" + numeroInscription
                + ", filiere=" + filiere
                + ", niveau=" + niveau + "]";
    }
}
