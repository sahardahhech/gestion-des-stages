package spring.stages.dto;

/**
 * Une ligne de statistique avec le détail par statut (bâtons empilés).
 */
public class StatDetailDTO extends StatDTO {

    private long enAttente;

    private long enCours;

    private long termines;

    public StatDetailDTO() {
        super();
    }

    public StatDetailDTO(String libelle, long enAttente, long enCours, long termines) {
        super(libelle, enAttente + enCours + termines);
        this.enAttente = enAttente;
        this.enCours = enCours;
        this.termines = termines;
    }

    public long getEnAttente() {
        return enAttente;
    }

    public void setEnAttente(long enAttente) {
        this.enAttente = enAttente;
    }

    public long getEnCours() {
        return enCours;
    }

    public void setEnCours(long enCours) {
        this.enCours = enCours;
    }

    public long getTermines() {
        return termines;
    }

    public void setTermines(long termines) {
        this.termines = termines;
    }
}
