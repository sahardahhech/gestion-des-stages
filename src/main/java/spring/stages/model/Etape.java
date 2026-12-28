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
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Étape de progression d'un stage, validée par l'encadrant.
 */
@Entity
public class Etape implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 100, message = "100 caractères au maximum")
    @Column(length = 100)
    private String libelle;

    private int ordre;

    private LocalDate echeance;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20)
    private StatutEtape statut = StatutEtape.EN_ATTENTE;

    // remplie au moment de la validation
    private LocalDate dateValidation;

    @ManyToOne(optional = false)
    private Stage stage;

    public Etape() {
        super();
    }

    public Etape(String libelle, int ordre, LocalDate echeance, Stage stage) {
        super();
        this.libelle = libelle;
        this.ordre = ordre;
        this.echeance = echeance;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public void setStatut(StatutEtape statut) {
        this.statut = statut;
    }

    public LocalDate getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDate dateValidation) {
        this.dateValidation = dateValidation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Etape [id=" + id
                + ", libelle=" + libelle
                + ", ordre=" + ordre
                + ", echeance=" + echeance
                + ", statut=" + statut + "]";
    }
}
