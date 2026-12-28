package spring.stages;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;
import spring.stages.exception.ErreursSecurite;

/**
 * Sécurité avec session (stateful), partagée par les pages Thymeleaf et l'interface CSR.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

    @Autowired
    private ErreursSecurite erreursSecurite;

    // static : évite une dépendance circulaire avec globalConfig
    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // utilisateurs et rôles lus dans la base de données
    @Autowired
    public void globalConfig(AuthenticationManagerBuilder auth, DataSource dataSource,
            PasswordEncoder passwordEncoder) throws Exception {
        auth.jdbcAuthentication()
            .dataSource(dataSource)
            .passwordEncoder(passwordEncoder)
            // la colonne actived bloque la connexion des comptes désactivés
            .usersByUsernameQuery("select username as principal, password as credentials, actived "
                    + "from users where username = ?")
            .authoritiesByUsernameQuery("select user_username as principal, roles_role as role "
                    + "from users_roles where user_username = ?")
            .rolePrefix("ROLE_");
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/login", "/css/**", "/js/**", "/img/**", "/csr/js/**").permitAll()

                // 1er contrôle : chaque interface est fermée aux autres rôles dès l'URL
                .requestMatchers("/etudiants/**", "/enseignants/**", "/entreprises/**", "/stages/**",
                        "/statistiques/**", "/csr/espace-admin.html", "/csr/admin").hasRole("ADMIN")
                .requestMatchers("/suivi/mes-etudiants", "/etapes/**", "/reunions/**",
                        "/observations/**", "/csr/espace-enseignant.html", "/csr/enseignant").hasRole("ENSEIGNANT")
                .requestMatchers("/suivi/mon-stage", "/avancements/**", "/livrables/**",
                        "/csr/espace-etudiant.html", "/csr/etudiant").hasRole("ETUDIANT")

                // mêmes règles pour l'API REST
                .requestMatchers("/api/etudiants/**", "/api/enseignants/**", "/api/entreprises/**",
                        "/api/statistiques/**").hasRole("ADMIN")
                .requestMatchers("/api/etapes/**", "/api/reunions/**", "/api/observations/**",
                        "/api/mes-etudiants", "/api/mes-stages").hasRole("ENSEIGNANT")
                .requestMatchers("/api/mon-stage/**").hasRole("ETUDIANT")
                // lecture d'un stage : le métier vérifie que l'utilisateur y a droit
                .requestMatchers(HttpMethod.GET, "/api/stages/*", "/api/stages/*/*").authenticated()
                .requestMatchers("/api/stages/**").hasRole("ADMIN")

                // 2e contrôle : @Secured dans les contrôleurs ; 3e : AccesMetierImpl pour les données
                .anyRequest().authenticated())
            // le navigateur n'exécute que les scripts de l'application
            .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; "
                    + "img-src 'self' data:; object-src 'none'; base-uri 'self'; "
                    + "form-action 'self'; frame-ancestors 'none'")))
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/accueil", true)
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .invalidateHttpSession(true)
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            // JSON 401 / 403 pour /api, pages habituelles pour le reste
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(erreursSecurite)
                .accessDeniedHandler(erreursSecurite));
        return http.build();
    }
}
