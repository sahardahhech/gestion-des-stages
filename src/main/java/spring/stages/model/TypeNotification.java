package spring.stages.model;

/**
 * Événement annoncé par une notification.
 */
public enum TypeNotification {

    MESSAGE("Message"),
    REUNION("Réunion"),
    OBSERVATION("Observation"),
    ETAPE("Étape"),
    AVANCEMENT("Avancement"),
    LIVRABLE("Livrable"),
    STAGE("Stage"),
    INFORMATION("Information");

    private final String libelle;

    TypeNotification(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
