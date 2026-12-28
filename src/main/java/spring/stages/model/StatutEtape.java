package spring.stages.model;

/**
 * États possibles d'une étape de progression.
 */
public enum StatutEtape {

    EN_ATTENTE("En attente"),
    VALIDEE("Validée");

    // texte affiché dans les pages
    private final String libelle;

    StatutEtape(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
