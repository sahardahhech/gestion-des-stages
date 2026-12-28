package spring.stages.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Événement ou information annoncé à un utilisateur.
 */
@Entity
public class Notification implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20)
    private TypeNotification type;

    @Column(length = 300)
    private String texte;

    private LocalDateTime date;

    private boolean lue;

    @ManyToOne(optional = false)
    private User destinataire;

    // vide pour une information ou un message de l'administration
    @ManyToOne
    private Stage stage;

    // page ouverte quand on choisit la notification ; vide : le suivi du stage
    @Column(length = 200)
    private String lien;

    public Notification() {
        super();
    }

    public Notification(TypeNotification type, String texte, LocalDateTime date, User destinataire,
            Stage stage, String lien) {
        super();
        this.type = type;
        this.texte = texte;
        this.date = date;
        this.destinataire = destinataire;
        this.stage = stage;
        this.lien = lien;
    }

    public String getLien() {
        if (lien != null) {
            return lien;
        }
        return (type == TypeNotification.MESSAGE ? "/messages/index?conversation=stage-" : "/suivi/stage?id=")
                + stage.getId();
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeNotification getType() {
        return type;
    }

    public void setType(TypeNotification type) {
        this.type = type;
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public boolean isLue() {
        return lue;
    }

    public void setLue(boolean lue) {
        this.lue = lue;
    }

    public User getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(User destinataire) {
        this.destinataire = destinataire;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Notification [id=" + id
                + ", type=" + type
                + ", lue=" + lue + "]";
    }
}
