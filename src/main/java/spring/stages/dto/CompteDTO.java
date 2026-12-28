package spring.stages.dto;

/**
 * Personne connectée, affichée dans la barre des pages CSR.
 */
public class CompteDTO {

    private String nom;

    public CompteDTO() {
        super();
    }

    public CompteDTO(String nom) {
        super();
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
