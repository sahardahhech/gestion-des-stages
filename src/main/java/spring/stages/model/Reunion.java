package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

/**
 * Réunion de suivi organisée par l'encadrant.
 */
@Entity
public class Reunion implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull(message = "La date est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime date;

    @NotBlank(message = "Le lieu est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    @Column(length = 100)
    private String lieu;

    @NotBlank(message = "L'ordre du jour est obligatoire")
    @Size(max = 500, message = "500 caractères au maximum")
    @Column(length = 500)
    private String ordreDuJour;

    @Size(max = 2000, message = "2000 caractères au maximum")
    @Column(length = 2000)
    private String compteRendu;

    @ManyToOne(optional = false)
    private Stage stage;

    public Reunion() {
        super();
    }

    public Reunion(LocalDateTime date, String lieu, String ordreDuJour, String compteRendu,
            Stage stage) {
        super();
        this.date = date;
        this.lieu = lieu;
        this.ordreDuJour = ordreDuJour;
        this.compteRendu = compteRendu;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Reunion [id=" + id
                + ", date=" + date
                + ", lieu=" + lieu + "]";
    }
}
