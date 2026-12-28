package spring.stages.exception;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import spring.stages.dto.ErreurDTO;

/**
 * Erreurs de l'API REST : toujours le même format JSON.
 */
@RestControllerAdvice(annotations = RestController.class)
@Order(1)
public class RESTExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RESTExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> saisieInvalide(MethodArgumentNotValidException e) {
        List<String> erreurs = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .sorted()
                .toList();
        return reponse(400, "Données invalides", erreurs);
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
    public ResponseEntity<ErreurDTO> requeteIllisible(Exception e) {
        return reponse(400, "Requête illisible : vérifiez le JSON et les identifiants", List.of());
    }

    @ExceptionHandler(DonneeInvalideException.class)
    public ResponseEntity<ErreurDTO> donneeInvalide(DonneeInvalideException e) {
        return reponse(400, e.getMessage(), List.of());
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<ErreurDTO> accesRefuse(AccesRefuseException e) {
        return reponse(403, e.getMessage(), List.of());
    }

    // levée par @Secured quand le rôle ne convient pas
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurDTO> roleInsuffisant(AccessDeniedException e) {
        return reponse(403, "Accès refusé", List.of());
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDTO> introuvable(RessourceIntrouvableException e) {
        return reponse(404, e.getMessage(), List.of());
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ErreurDTO> conflit(ConflitException e) {
        return reponse(409, e.getMessage(), List.of());
    }

    // contrainte de la base (unicité, clé étrangère) non détectée avant par le métier
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurDTO> contrainteBase(DataIntegrityViolationException e) {
        return reponse(409, "Opération refusée : conflit avec des données existantes", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurDTO> autre(Exception e) {
        // erreurs de Spring MVC qui ont déjà un code (415, 406...)
        if (e instanceof ErrorResponse erreurSpring) {
            return reponse(erreurSpring.getStatusCode().value(), "Requête refusée", List.of());
        }
        log.error("Erreur inattendue dans l'API", e);
        return reponse(500, "Erreur interne", List.of());
    }

    private ResponseEntity<ErreurDTO> reponse(int code, String message, List<String> erreurs) {
        return ResponseEntity.status(code).body(new ErreurDTO(code, message, erreurs));
    }
}
