package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Observation ou recommandation de l'encadrant.
 */
@Entity
public class Observation implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull(message = "Le type est obligatoire")
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20)
    private TypeObservation type;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 1000, message = "1000 caractères au maximum")
    @Column(length = 1000)
    private String contenu;

    private LocalDate date;

    @ManyToOne(optional = false)
    private Stage stage;

    public Observation() {
        super();
    }

    public Observation(TypeObservation type, String contenu, LocalDate date, Stage stage) {
        super();
        this.type = type;
        this.contenu = contenu;
        this.date = date;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Observation [id=" + id
                + ", type=" + type
                + ", date=" + date + "]";
    }
}
