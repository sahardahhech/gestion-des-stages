package spring.stages.exception;

/**
 * Donnée refusée, par exemple des dates incohérentes (code 400).
 */
public class DonneeInvalideException extends RegleMetierException {

    private static final long serialVersionUID = 1L;

    public DonneeInvalideException(String champ, String message) {
        super(champ, message);
    }
}
