package spring.stages.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Format unique des erreurs de l'API REST.
 */
public class ErreurDTO {

    // code HTTP
    private int code;

    private String message;

    // détail par champ, vide si l'erreur n'est pas une erreur de saisie
    private List<String> erreurs = new ArrayList<>();

    public ErreurDTO() {
        super();
    }

    public ErreurDTO(int code, String message, List<String> erreurs) {
        super();
        this.code = code;
        this.message = message;
        this.erreurs = erreurs;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getErreurs() {
        return erreurs;
    }

    public void setErreurs(List<String> erreurs) {
        this.erreurs = erreurs;
    }
}
