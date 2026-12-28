package spring.stages.dto;

/**
 * Une ligne de statistique : un libellé et un nombre de stages.
 */
public class StatDTO {

    private String libelle;

    private long nombre;

    public StatDTO() {
        super();
    }

    public StatDTO(String libelle, long nombre) {
        super();
        this.libelle = libelle;
        this.nombre = nombre;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public long getNombre() {
        return nombre;
    }

    public void setNombre(long nombre) {
        this.nombre = nombre;
    }
}
