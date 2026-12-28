package spring.stages.exception;

import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Erreurs des pages Thymeleaf : affichées dans la vue « error ».
 * Les autres erreurs (403 de @Secured, 404, 500) arrivent aussi sur cette vue par Spring Boot.
 */
@ControllerAdvice(annotations = Controller.class)
@Order(2)
public class SSRExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ModelAndView introuvable(RessourceIntrouvableException e) {
        return page(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ModelAndView accesRefuse(AccesRefuseException e) {
        return page(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ModelAndView regleMetier(RegleMetierException e) {
        return page(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView contrainteBase(DataIntegrityViolationException e) {
        return page(HttpStatus.CONFLICT, "Opération refusée : conflit avec des données existantes");
    }

    private ModelAndView page(HttpStatus code, String message) {
        ModelAndView vue = new ModelAndView("error", code);
        vue.addObject("status", code.value());
        vue.addObject("messageErreur", message);
        return vue;
    }
}
