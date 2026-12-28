package spring.stages.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Entreprise d'accueil.
 */
@Entity
public class Entreprise implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "La raison sociale est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    @Column(length = 100)
    private String raisonSociale;

    @NotBlank(message = "Le secteur est obligatoire")
    @Size(max = 80, message = "80 caractères au maximum")
    @Column(length = 80)
    private String secteur;

    @NotBlank(message = "L'adresse est obligatoire")
    @Size(max = 200, message = "200 caractères au maximum")
    @Column(length = 200)
    private String adresse;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Adresse email invalide")
    @Size(max = 100, message = "100 caractères au maximum")
    @Column(length = 100)
    private String email;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "[0-9+ ]{8,20}", message = "Entre 8 et 20 chiffres")
    @Column(length = 20)
    private String telephone;

    // pas de cascade : une entreprise qui a des stages ne peut pas être supprimée
    @OneToMany(mappedBy = "entreprise")
    private Collection<Stage> stages = new ArrayList<>();

    public Entreprise() {
        super();
    }

    public Entreprise(String raisonSociale, String secteur, String adresse, String email,
            String telephone) {
        super();
        this.raisonSociale = raisonSociale;
        this.secteur = secteur;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Collection<Stage> getStages() {
        return stages;
    }

    public void setStages(Collection<Stage> stages) {
        this.stages = stages;
    }

    @Override
    public String toString() {
        return "Entreprise [id=" + id
                + ", raisonSociale=" + raisonSociale
                + ", secteur=" + secteur + "]";
    }
}
