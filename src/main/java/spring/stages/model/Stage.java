package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Stage d'un étudiant dans une entreprise.
 * Les éléments de suivi (étapes, réunions...) sont supprimés avec le stage.
 */
@Entity
public class Stage implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 150, message = "150 caractères au maximum")
    @Column(length = 150)
    private String sujet;

    @Size(max = 1000, message = "1000 caractères au maximum")
    @Column(length = 1000)
    private String description;

    @NotNull(message = "La date de début est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFin;

    // enregistré en VARCHAR pour pouvoir ajouter un statut plus tard
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20)
    private StatutStage statut = StatutStage.EN_ATTENTE;

    // un seul stage par étudiant (hypothèse H-1)
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre")
    private Collection<Etape> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date DESC")
    private Collection<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date DESC, id DESC")
    private Collection<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date DESC, id DESC")
    private Collection<Avancement> avancements = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDepot DESC, id DESC")
    private Collection<Livrable> livrables = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date, id")
    private Collection<Message> messages = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<Notification> notifications = new ArrayList<>();

    public Stage() {
        super();
    }

    public Stage(String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
            StatutStage statut, Etudiant etudiant, Entreprise entreprise) {
        super();
        this.sujet = sujet;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public Collection<Etape> getEtapes() {
        return etapes;
    }

    public void setEtapes(Collection<Etape> etapes) {
        this.etapes = etapes;
    }

    public Collection<Reunion> getReunions() {
        return reunions;
    }

    public void setReunions(Collection<Reunion> reunions) {
        this.reunions = reunions;
    }

    public Collection<Observation> getObservations() {
        return observations;
    }

    public void setObservations(Collection<Observation> observations) {
        this.observations = observations;
    }

    public Collection<Avancement> getAvancements() {
        return avancements;
    }

    public void setAvancements(Collection<Avancement> avancements) {
        this.avancements = avancements;
    }

    public Collection<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(Collection<Livrable> livrables) {
        this.livrables = livrables;
    }

    public Collection<Message> getMessages() {
        return messages;
    }

    public void setMessages(Collection<Message> messages) {
        this.messages = messages;
    }

    public Collection<Notification> getNotifications() {
        return notifications;
    }

    public void setNotifications(Collection<Notification> notifications) {
        this.notifications = notifications;
    }

    // ----- valeurs calculées à partir des dates et des étapes (rien n'est enregistré en base)

    public long getDuree() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
    }

    // jours qui restent à faire, dernier jour compris
    public long getJoursRestants() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate depart = aujourdhui.isBefore(dateDebut) ? dateDebut : aujourdhui;
        return Math.max(0, ChronoUnit.DAYS.between(depart, dateFin) + 1);
    }

    // part de la période déjà passée, de 0 à 100
    public long getTempsEcoule() {
        return Math.round((getDuree() - getJoursRestants()) * 100.0 / getDuree());
    }

    // travail réalisé : part des étapes validées par l'encadrant, de 0 à 100
    public int getPourcentage() {
        if (etapes.isEmpty()) {
            return 0;
        }
        long validees = etapes.stream().filter(e -> e.getStatut() == StatutEtape.VALIDEE).count();
        return (int) (validees * 100 / etapes.size());
    }

    @Override
    public String toString() {
        return "Stage [id=" + id
                + ", sujet=" + sujet
                + ", dateDebut=" + dateDebut
                + ", dateFin=" + dateFin
                + ", statut=" + statut + "]";
    }
}
