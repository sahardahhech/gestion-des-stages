package spring.stages.exception;

/**
 * Identifiant inconnu (code 404).
 */
public class RessourceIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
