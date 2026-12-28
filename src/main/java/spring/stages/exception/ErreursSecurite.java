package spring.stages.exception;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import spring.stages.dto.ErreurDTO;

/**
 * Réponses de Spring Security : JSON pour l'API, page de connexion ou d'erreur pour le SSR.
 */
@Component
public class ErreursSecurite implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Autowired
    private ObjectMapper objectMapper;

    // utilisateur non connecté
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException e) throws IOException {
        if (estApi(request)) {
            ecrireJson(response, 401, "Authentification nécessaire");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    // utilisateur connecté mais non autorisé, ou jeton CSRF absent
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException e) throws IOException {
        if (estApi(request)) {
            ecrireJson(response, 403, "Accès refusé");
        } else {
            response.sendError(403);
        }
    }

    private boolean estApi(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }

    private void ecrireJson(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), new ErreurDTO(code, message, List.of()));
    }
}
