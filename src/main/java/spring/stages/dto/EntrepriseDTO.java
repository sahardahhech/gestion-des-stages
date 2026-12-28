package spring.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Entreprise échangée par l'API REST.
 */
public class EntrepriseDTO {

    private Long id;

    @NotBlank(message = "La raison sociale est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    private String raisonSociale;

    @NotBlank(message = "Le secteur est obligatoire")
    @Size(max = 80, message = "80 caractères au maximum")
    private String secteur;

    @NotBlank(message = "L'adresse est obligatoire")
    @Size(max = 200, message = "200 caractères au maximum")
    private String adresse;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Adresse email invalide")
    @Size(max = 100, message = "100 caractères au maximum")
    private String email;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "[0-9+ ]{8,20}", message = "Entre 8 et 20 chiffres")
    private String telephone;

    public EntrepriseDTO() {
        super();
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
}
