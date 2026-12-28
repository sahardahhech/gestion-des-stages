package spring.stages.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Message d'une conversation, vu par l'utilisateur connecté.
 */
public class MessageDTO {

    private Long id;

    @NotBlank(message = "Le message est vide")
    @Size(max = 1000, message = "1000 caractères au maximum")
    private String contenu;

    private LocalDateTime date;

    private String auteurNom;

    // vrai si l'utilisateur connecté a écrit le message
    private boolean deMoi;

    private boolean lu;

    public MessageDTO() {
        super();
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

    public String getAuteurNom() {
        return auteurNom;
    }

    public void setAuteurNom(String auteurNom) {
        this.auteurNom = auteurNom;
    }

    public boolean isDeMoi() {
        return deMoi;
    }

    public void setDeMoi(boolean deMoi) {
        this.deMoi = deMoi;
    }

    public boolean isLu() {
        return lu;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }
}
