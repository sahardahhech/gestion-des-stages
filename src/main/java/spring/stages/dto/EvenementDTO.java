package spring.stages.dto;

import java.time.LocalDate;

/**
 * Date importante d'un stage, affichée dans le calendrier.
 */
public class EvenementDTO {

    private LocalDate jour;

    // debut, etape, reunion ou fin
    private String type;

    private String titre;

    private String detail;

    private String lien;

    public EvenementDTO() {
        super();
    }

    public EvenementDTO(LocalDate jour, String type, String titre, String detail, String lien) {
        super();
        this.jour = jour;
        this.type = type;
        this.titre = titre;
        this.detail = detail;
        this.lien = lien;
    }

    public LocalDate getJour() {
        return jour;
    }

    public void setJour(LocalDate jour) {
        this.jour = jour;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }
}
