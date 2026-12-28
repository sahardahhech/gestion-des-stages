package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Message d'une conversation. Il y a deux sortes de conversations :
 * - par stage, entre l'étudiant et son encadrant (stage est rempli) ;
 * - par personne, entre un étudiant ou un enseignant et l'administration (personne est remplie).
 */
@Entity
public class Message implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "Le message est vide")
    @Size(max = 1000, message = "1000 caractères au maximum")
    @Column(length = 1000)
    private String contenu;

    private LocalDateTime date;

    // vrai quand l'autre personne a ouvert la conversation
    private boolean lu;

    @ManyToOne(optional = false)
    private User auteur;

    @ManyToOne
    private Stage stage;

    @ManyToOne
    private Personne personne;

    public Message() {
        super();
    }

    public Message(String contenu, LocalDateTime date, User auteur, Stage stage) {
        super();
        this.contenu = contenu;
        this.date = date;
        this.auteur = auteur;
        this.stage = stage;
    }

    public Message(String contenu, LocalDateTime date, User auteur, Personne personne) {
        super();
        this.contenu = contenu;
        this.date = date;
        this.auteur = auteur;
        this.personne = personne;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public boolean isLu() {
        return lu;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }

    public User getAuteur() {
        return auteur;
    }

    public void setAuteur(User auteur) {
        this.auteur = auteur;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Personne getPersonne() {
        return personne;
    }

    public void setPersonne(Personne personne) {
        this.personne = personne;
    }

    @Override
    public String toString() {
        return "Message [id=" + id
                + ", date=" + date
                + ", lu=" + lu + "]";
    }
}
