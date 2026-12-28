package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import spring.stages.model.TypeObservation;

/**
 * Observation ou recommandation échangée par l'API REST.
 */
public class ObservationDTO {

    private Long id;

    @NotNull(message = "Le stage est obligatoire")
    private Long stageId;

    @NotNull(message = "Le type est obligatoire")
    private TypeObservation type;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 1000, message = "1000 caractères au maximum")
    private String contenu;

    private LocalDate date;

    public ObservationDTO() {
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

    public TypeObservation getType() {
        return type;
    }

    public void setType(TypeObservation type) {
        this.type = type;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
