package spring.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/**
 * Avancement échangé par l'API REST.
 */
public class AvancementDTO {

    private Long id;

    @NotNull(message = "La date est obligatoire")
    @PastOrPresent(message = "La date ne peut pas être dans le futur")
    private LocalDate date;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "1000 caractères au maximum")
    private String description;

    @NotNull(message = "Le pourcentage est obligatoire")
    @Min(value = 0, message = "Entre 0 et 100")
    @Max(value = 100, message = "Entre 0 et 100")
    private Integer pourcentage;

    public AvancementDTO() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPourcentage() {
        return pourcentage;
    }

    public void setPourcentage(Integer pourcentage) {
        this.pourcentage = pourcentage;
    }
}
