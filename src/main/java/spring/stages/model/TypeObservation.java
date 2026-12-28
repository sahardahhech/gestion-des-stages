package spring.stages.model;

/**
 * Nature d'une remarque de l'encadrant.
 */
public enum TypeObservation {

    OBSERVATION("Observation"),
    RECOMMANDATION("Recommandation");

    // texte affiché dans les pages
    private final String libelle;

    TypeObservation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
