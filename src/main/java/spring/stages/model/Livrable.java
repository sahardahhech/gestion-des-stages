package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Livrable déposé par l'étudiant sous forme de lien (pas d'envoi de fichier).
 */
@Entity
public class Livrable implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    @Column(length = 100)
    private String titre;

    @Size(max = 1000, message = "1000 caractères au maximum")
    @Column(length = 1000)
    private String description;

    @NotBlank(message = "Le lien est obligatoire")
    @Size(max = 500, message = "500 caractères au maximum")
    @Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
    @Column(length = 500)
    private String lien;

    private LocalDate dateDepot;

    @ManyToOne(optional = false)
    private Stage stage;

    public Livrable() {
        super();
    }

    public Livrable(String titre, String description, String lien, LocalDate dateDepot,
            Stage stage) {
        super();
        this.titre = titre;
        this.description = description;
        this.lien = lien;
        this.dateDepot = dateDepot;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public LocalDate getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDate dateDepot) {
        this.dateDepot = dateDepot;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Livrable [id=" + id
                + ", titre=" + titre
                + ", lien=" + lien
                + ", dateDepot=" + dateDepot + "]";
    }
}
