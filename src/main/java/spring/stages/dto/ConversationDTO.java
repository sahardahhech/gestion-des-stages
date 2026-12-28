package spring.stages.dto;

import java.time.LocalDateTime;

/**
 * Conversation dans la liste de la messagerie.
 */
public class ConversationDTO {

    // « stage-3 » (étudiant et encadrant) ou « personne-12 » (personne et administration)
    private String cle;

    // null : l'étudiant n'a pas encore d'encadrant
    private String interlocuteur;

    private String sujet;

    // fiche ou suivi à ouvrir, null s'il n'y en a pas
    private String lien;

    private String dernierMessage;

    private LocalDateTime date;

    private long nonLus;

    public ConversationDTO() {
        super();
    }

    public ConversationDTO(String cle, String interlocuteur, String sujet, String lien, String dernierMessage, LocalDateTime date, long nonLus) {
        super();
        this.cle = cle;
        this.interlocuteur = interlocuteur;
        this.sujet = sujet;
        this.lien = lien;
        this.dernierMessage = dernierMessage;
        this.date = date;
        this.nonLus = nonLus;
    }

    public String getCle() {
        return cle;
    }

    public void setCle(String cle) {
        this.cle = cle;
    }

    public String getInterlocuteur() {
        return interlocuteur;
    }

    public void setInterlocuteur(String interlocuteur) {
        this.interlocuteur = interlocuteur;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public String getDernierMessage() {
        return dernierMessage;
    }

    public void setDernierMessage(String dernierMessage) {
        this.dernierMessage = dernierMessage;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public long getNonLus() {
        return nonLus;
    }

    public void setNonLus(long nonLus) {
        this.nonLus = nonLus;
    }
}
