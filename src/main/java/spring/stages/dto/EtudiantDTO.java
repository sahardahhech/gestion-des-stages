package spring.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Étudiant échangé par l'API REST.
 */
public class EtudiantDTO {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50, message = "50 caractères au maximum")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50, message = "50 caractères au maximum")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Adresse email invalide")
    @Size(max = 100, message = "100 caractères au maximum")
    private String email;

    @NotBlank(message = "Le numéro d'inscription est obligatoire")
    @Size(max = 30, message = "30 caractères au maximum")
    private String numeroInscription;

    @NotBlank(message = "La filière est obligatoire")
    @Size(max = 80, message = "80 caractères au maximum")
    private String filiere;

    @NotBlank(message = "Le niveau est obligatoire")
    @Size(max = 30, message = "30 caractères au maximum")
    private String niveau;

    // null si aucun enseignant n'est affecté
    private Long encadrantId;

    private String encadrantNom;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Entre 3 et 50 caractères")
    private String username;

    // accepté en entrée, jamais renvoyé dans une réponse
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String motDePasse;

    private boolean actived = true;

    public EtudiantDTO() {
        super();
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

    public Long getEncadrantId() {
        return encadrantId;
    }

    public void setEncadrantId(Long encadrantId) {
        this.encadrantId = encadrantId;
    }

    public String getEncadrantNom() {
        return encadrantNom;
    }

    public void setEncadrantNom(String encadrantNom) {
        this.encadrantNom = encadrantNom;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean isActived() {
        return actived;
    }

    public void setActived(boolean actived) {
        this.actived = actived;
    }
}
