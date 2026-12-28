package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

/**
 * Avancement des travaux déclaré par l'étudiant.
 */
@Entity
public class Avancement implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull(message = "La date est obligatoire")
    @PastOrPresent(message = "La date ne peut pas être dans le futur")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "1000 caractères au maximum")
    @Column(length = 1000)
    private String description;

    @NotNull(message = "Le pourcentage est obligatoire")
    @Min(value = 0, message = "Entre 0 et 100")
    @Max(value = 100, message = "Entre 0 et 100")
    private Integer pourcentage;

    @ManyToOne(optional = false)
    private Stage stage;

    public Avancement() {
        super();
    }

    public Avancement(LocalDate date, String description, Integer pourcentage, Stage stage) {
        super();
        this.date = date;
        this.description = description;
        this.pourcentage = pourcentage;
        this.stage = stage;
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

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Avancement [id=" + id
                + ", date=" + date
                + ", pourcentage=" + pourcentage + "]";
    }
}
