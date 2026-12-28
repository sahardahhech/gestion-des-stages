package spring.stages.exception;

/**
 * Règle métier non respectée, liée à un champ du formulaire.
 */
public class RegleMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // champ du formulaire concerné
    private final String champ;

    public RegleMetierException(String champ, String message) {
        super(message);
        this.champ = champ;
    }

    public String getChamp() {
        return champ;
    }
}
