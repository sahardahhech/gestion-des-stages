package spring.stages.dto;

/**
 * Résultat de la recherche, avec la page à ouvrir.
 */
public class ResultatDTO {

    private String type;

    private String titre;

    private String detail;

    private String lien;

    public ResultatDTO() {
        super();
    }

    public ResultatDTO(String type, String titre, String detail, String lien) {
        super();
        this.type = type;
        this.titre = titre;
        this.detail = detail;
        this.lien = lien;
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
