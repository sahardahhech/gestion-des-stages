package spring.stages.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Réunion de suivi échangée par l'API REST.
 */
public class ReunionDTO {

    private Long id;

    @NotNull(message = "Le stage est obligatoire")
    private Long stageId;

    @NotNull(message = "La date est obligatoire")
    private LocalDateTime date;

    @NotBlank(message = "Le lieu est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    private String lieu;

    @NotBlank(message = "L'ordre du jour est obligatoire")
    @Size(max = 500, message = "500 caractères au maximum")
    private String ordreDuJour;

    @Size(max = 2000, message = "2000 caractères au maximum")
    private String compteRendu;

    public ReunionDTO() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getOrdreDuJour() {
        return ordreDuJour;
    }

    public void setOrdreDuJour(String ordreDuJour) {
        this.ordreDuJour = ordreDuJour;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }
}
