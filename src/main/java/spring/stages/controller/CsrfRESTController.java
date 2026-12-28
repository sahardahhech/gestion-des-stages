package spring.stages.controller;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Donne le jeton CSRF à l'interface CSR, qui le renvoie dans l'en-tête X-CSRF-TOKEN.
 */
@RestController
@RequestMapping("/api/csrf")
public class CsrfRESTController {

    @GetMapping
    public CsrfToken jeton(CsrfToken jeton) {
        return jeton;
    }
}
