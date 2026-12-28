package spring.stages.exception;

/**
 * Conflit avec une donnée existante, par exemple un doublon (code 409).
 */
public class ConflitException extends RegleMetierException {

    private static final long serialVersionUID = 1L;

    public ConflitException(String champ, String message) {
        super(champ, message);
    }
}
