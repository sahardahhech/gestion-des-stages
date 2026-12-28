package spring.stages.model;

/**
 * États possibles d'un stage.
 */
public enum StatutStage {

    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    TERMINE("Terminé");

    // texte affiché dans les pages
    private final String libelle;

    StatutStage(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
