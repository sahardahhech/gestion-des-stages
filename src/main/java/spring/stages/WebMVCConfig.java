package spring.stages;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Associations simples URL / vue, sans contrôleur.
 */
@Configuration
public class WebMVCConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("bienvenue");
        registry.addViewController("/login").setViewName("login");
        // pages CSR : adresses sans « .html »
        registry.addViewController("/csr/admin").setViewName("forward:/csr/espace-admin.html");
        registry.addViewController("/csr/enseignant").setViewName("forward:/csr/espace-enseignant.html");
        registry.addViewController("/csr/etudiant").setViewName("forward:/csr/espace-etudiant.html");
    }
}
