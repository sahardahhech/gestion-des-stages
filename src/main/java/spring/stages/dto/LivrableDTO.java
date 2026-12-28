package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Livrable échangé par l'API REST.
 */
public class LivrableDTO {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    private String titre;

    @Size(max = 1000, message = "1000 caractères au maximum")
    private String description;

    @NotBlank(message = "Le lien est obligatoire")
    @Size(max = 500, message = "500 caractères au maximum")
    @Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
    private String lien;

    private LocalDate dateDepot;

    public LivrableDTO() {
        super();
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
}
