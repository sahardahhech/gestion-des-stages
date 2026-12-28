package spring.stages.exception;

/**
 * L'utilisateur connecté n'a pas le droit de voir ou modifier ces données (code 403).
 */
public class AccesRefuseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccesRefuseException(String message) {
        super(message);
    }
}
