package spring.stages.exception;

import java.util.List;
import java.util.Map;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

/**
 * Erreurs traitées par Spring Boot hors des contrôleurs (URL inconnue...) :
 * ajoute les mêmes champs que ErreurDTO, pour garder un JSON homogène.
 */
@Component
public class ErreursAttributs extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest requete, ErrorAttributeOptions options) {
        Map<String, Object> attributs = super.getErrorAttributes(requete, options);
        attributs.put("code", attributs.get("status"));
        attributs.put("message", attributs.get("error"));
        attributs.put("erreurs", List.of());
        return attributs;
    }
}
