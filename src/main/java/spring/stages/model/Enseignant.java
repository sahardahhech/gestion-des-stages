package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Enseignant encadrant.
 */
@Entity
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Personne {

    @NotBlank(message = "La spécialité est obligatoire")
    @Size(max = 80, message = "80 caractères au maximum")
    @Column(length = 80)
    private String specialite;

    @NotBlank(message = "Le grade est obligatoire")
    @Size(max = 50, message = "50 caractères au maximum")
    @Column(length = 50)
    private String grade;

    // pas de cascade : supprimer un enseignant ne doit jamais supprimer ses étudiants
    @OneToMany(mappedBy = "encadrant")
    private Collection<Etudiant> etudiants = new ArrayList<>();

    public Enseignant() {
        super();
    }

    public Enseignant(String nom, String prenom, String email, User user, String specialite,
            String grade) {
        super(nom, prenom, email, user);
        this.specialite = specialite;
        this.grade = grade;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Collection<Etudiant> getEtudiants() {
        return etudiants;
    }

    public void setEtudiants(Collection<Etudiant> etudiants) {
        this.etudiants = etudiants;
    }

    @Override
    public String toString() {
        return "Enseignant [id=" + getId()
                + ", nom=" + getNom()
                + ", prenom=" + getPrenom()
                + ", specialite=" + specialite
                + ", grade=" + grade + "]";
    }
}
