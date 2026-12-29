package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.repository.EtudiantRepository;

/**
 * Droits d'accès des trois rôles, côté pages (SSR) et côté API REST.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DroitsAccesTest {

    private static final RequestPostProcessor ADMIN = user("admin").roles("ADMIN");
    private static final RequestPostProcessor ENSEIGNANT1 = user("enseignant1").roles("ENSEIGNANT");
    private static final RequestPostProcessor ETUDIANT1 = user("etudiant1").roles("ETUDIANT");
    private static final String AVANCEMENT =
            "{\"date\":\"2026-01-05\",\"description\":\"%s\",\"pourcentage\":90}";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EtudiantRepository etudiantRepository;

    private Long stageDe(String username) {
        return etudiantRepository.findByUserUsername(username).orElseThrow().getStage().getId();
    }

    @Test
    void sansConnexion() throws Exception {
        mvc.perform(get("/etudiants/index")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/api/stages")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void connexionEtCompteDesactive() throws Exception {
        mvc.perform(formLogin().user("etudiant1").password("etudiant123"))
                .andExpect(authenticated().withRoles("ETUDIANT")).andExpect(redirectedUrl("/accueil"));
        mvc.perform(formLogin().user("etudiant1").password("faux")).andExpect(unauthenticated());

        etudiantRepository.findByUserUsername("etudiant1").orElseThrow().getUser().setActived(false);
        etudiantRepository.flush();
        mvc.perform(formLogin().user("etudiant1").password("etudiant123")).andExpect(unauthenticated());
    }

    @ParameterizedTest
    @ValueSource(strings = { "/etudiants/index", "/enseignants/index", "/entreprises/index", "/stages/index",
            "/statistiques/index", "/csr/espace-admin.html", "/csr/admin", "/etudiants/form", "/enseignants/form",
            "/entreprises/form", "/stages/form" })
    void lesPagesAdminSontReserveesAdmin(String url) throws Exception {
        mvc.perform(get(url).with(ADMIN)).andExpect(status().isOk());
        mvc.perform(get(url).with(ENSEIGNANT1)).andExpect(status().isForbidden());
        mvc.perform(get(url).with(ETUDIANT1)).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = { "/suivi/mes-etudiants", "/csr/espace-enseignant.html", "/csr/enseignant", "/api/mes-etudiants",
            "/api/mes-stages" })
    void lesPagesEnseignantSontReserveesEnseignant(String url) throws Exception {
        mvc.perform(get(url).with(ENSEIGNANT1)).andExpect(status().isOk());
        mvc.perform(get(url).with(ADMIN)).andExpect(status().isForbidden());
        mvc.perform(get(url).with(ETUDIANT1)).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = { "/suivi/mon-stage", "/avancements/form", "/livrables/form",
            "/csr/espace-etudiant.html", "/csr/etudiant", "/api/mon-stage" })
    void lEspaceEtudiantEstReserveAuxEtudiants(String url) throws Exception {
        mvc.perform(get(url).with(ETUDIANT1)).andExpect(status().isOk());
        mvc.perform(get(url).with(ADMIN)).andExpect(status().isForbidden());
        mvc.perform(get(url).with(ENSEIGNANT1)).andExpect(status().isForbidden());
    }

    // les actions aussi, même avec un jeton CSRF valide
    @ParameterizedTest
    @ValueSource(strings = { "/etudiants/save", "/etudiants/delete", "/enseignants/update", "/entreprises/delete",
            "/stages/save", "/stages/delete", "/etapes/valider", "/reunions/save", "/reunions/delete",
            "/observations/save", "/api/etudiants", "/api/stages", "/api/reunions", "/api/observations" })
    void unEtudiantNePeutLancerAucuneActionDesAutresRoles(String url) throws Exception {
        mvc.perform(post(url).param("id", "1").with(ETUDIANT1).with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void chaqueRoleASonTableauDeBord() throws Exception {
        mvc.perform(get("/accueil").with(ADMIN)).andExpect(view().name("accueil/admin"));
        mvc.perform(get("/accueil").with(ENSEIGNANT1)).andExpect(view().name("accueil/enseignant"));
        mvc.perform(get("/accueil").with(ETUDIANT1)).andExpect(view().name("accueil/etudiant"));
        // étudiant sans stage : page vide, sans erreur
        mvc.perform(get("/accueil").with(user("etudiant3").roles("ETUDIANT"))).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/etudiants", "/api/enseignants", "/api/entreprises", "/api/stages",
            "/api/statistiques/statut" })
    void lApiAdminEstReserveeAdmin(String url) throws Exception {
        mvc.perform(get(url).with(ADMIN)).andExpect(status().isOk());
        mvc.perform(get(url).with(ENSEIGNANT1)).andExpect(status().isForbidden());
        mvc.perform(get(url).with(ETUDIANT1)).andExpect(status().isForbidden());
    }

    @Test
    void unEtudiantNeLitPasLeStageDUnAutre() throws Exception {
        Long autre = stageDe("etudiant2");
        mvc.perform(get("/api/stages/{id}", autre).with(ETUDIANT1)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
        mvc.perform(get("/api/stages/{id}/livrables", autre).with(ETUDIANT1)).andExpect(status().isForbidden());
        mvc.perform(get("/suivi/stage").param("id", autre.toString()).with(ETUDIANT1))
                .andExpect(status().isForbidden()).andExpect(view().name("error"));
        mvc.perform(get("/api/stages/{id}", stageDe("etudiant1")).with(ETUDIANT1)).andExpect(status().isOk());
    }

    @Test
    void unEnseignantNeVoitQueSesEtudiants() throws Exception {
        mvc.perform(get("/suivi/mes-etudiants").with(ENSEIGNANT1)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Amine Gharbi")))
                .andExpect(content().string(not(containsString("Ines Mansour"))));
        mvc.perform(get("/api/stages/{id}", stageDe("etudiant2")).with(ENSEIGNANT1))
                .andExpect(status().isForbidden());
    }

    @Test
    void lesMotsDePasseNeSontJamaisRenvoyes() throws Exception {
        mvc.perform(get("/api/etudiants").with(ADMIN)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").exists())
                .andExpect(content().string(not(containsString("motDePasse"))))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void ecritureParLApiEtJetonCsrf() throws Exception {
        String url = "/api/mon-stage/avancements";
        mvc.perform(post(url).with(ETUDIANT1).contentType(MediaType.APPLICATION_JSON)
                .content(AVANCEMENT.formatted("Test"))).andExpect(status().isForbidden());
        mvc.perform(post(url).with(ETUDIANT1).with(csrf().asHeader()).contentType(MediaType.APPLICATION_JSON)
                .content(AVANCEMENT.formatted("Test"))).andExpect(status().isCreated())
                // une étape validée sur cinq : le 90 envoyé par le navigateur est ignoré
                .andExpect(jsonPath("$.pourcentage").value(20));
        mvc.perform(post(url).with(ETUDIANT1).with(csrf().asHeader()).contentType(MediaType.APPLICATION_JSON)
                .content(AVANCEMENT.formatted(""))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0]").value("description : La description est obligatoire"));
    }

    @Test
    void lEspaceReactNeRecoitQueLesEtudiantsDeLEnseignant() throws Exception {
        mvc.perform(get("/api/mes-etudiants").with(ENSEIGNANT1)).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].username").value("etudiant1"))
                .andExpect(jsonPath("$[0].motDePasse").doesNotExist());
        mvc.perform(get("/api/mes-stages").with(ENSEIGNANT1)).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(stageDe("etudiant1")));
    }

    @Test
    void leNomDeLaPersonneEstAffiche() throws Exception {
        mvc.perform(get("/accueil").with(ENSEIGNANT1)).andExpect(content().string(containsString("Karim Ben Salah")))
                .andExpect(content().string(not(containsString("enseignant1"))));
        mvc.perform(get("/accueil").with(ETUDIANT1)).andExpect(content().string(containsString("Bonjour, <span>Amine Gharbi")))
                .andExpect(content().string(not(containsString("etudiant1"))));
        mvc.perform(get("/api/compte").with(ETUDIANT1)).andExpect(jsonPath("$.nom").value("Amine Gharbi"));
        mvc.perform(get("/api/compte").with(ADMIN)).andExpect(jsonPath("$.nom").value("Administrateur"));
        mvc.perform(get("/api/compte")).andExpect(status().isUnauthorized());
    }

    @Test
    void leFiltreEstConserveDansLaPage() throws Exception {
        mvc.perform(get("/etudiants/index").param("critere", "societe").param("motCle", "logiciels").with(ADMIN))
                .andExpect(content().string(containsString("Amine Gharbi")))
                .andExpect(content().string(not(containsString("Ines Mansour"))))
                .andExpect(content().string(containsString("value=\"societe\" selected")));
        mvc.perform(get("/stages/index").param("critere", "etudiant").param("motCle", "ines").with(ADMIN))
                .andExpect(content().string(containsString("Supervision")))
                .andExpect(content().string(not(containsString("gestion de stock"))));
    }

    @Test
    void codesIntrouvableEtSuppression() throws Exception {
        mvc.perform(get("/api/etudiants/999999").with(ADMIN)).andExpect(status().isNotFound());
        Long id = etudiantRepository.findByUserUsername("etudiant3").orElseThrow().getId();
        mvc.perform(delete("/api/etudiants/{id}", id).with(ADMIN).with(csrf().asHeader()))
                .andExpect(status().isNoContent());
    }

    @Test
    void unFormulaireInvalideRevientAvecSesErreurs() throws Exception {
        mvc.perform(post("/etudiants/save").with(ADMIN).with(csrf()).param("nom", "").param("email", "faux"))
                .andExpect(status().isOk()).andExpect(view().name("etudiants/form"))
                .andExpect(model().attributeHasFieldErrors("etudiant", "nom", "email"));
    }

    @Test
    void laRechercheOuvreUnePageEtRespecteLesRoles() throws Exception {
        Long id = etudiantRepository.findByUserUsername("etudiant1").orElseThrow().getId();
        mvc.perform(get("/recherche").param("motCle", "gharbi AMINE").with(ADMIN))
                .andExpect(redirectedUrl("/etudiants/fiche?id=" + id));
        mvc.perform(get("/recherche").param("motCle", "telecom").with(ADMIN)).andExpect(view().name("recherche"))
                .andExpect(content().string(containsString("Exemple Télécom")));
        mvc.perform(get("/etudiants/fiche").param("id", id.toString()).with(ADMIN)).andExpect(status().isOk());
        mvc.perform(get("/etudiants/fiche").param("id", id.toString()).with(ENSEIGNANT1))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/recherche").param("motCle", "ines").with(ADMIN))
                .andExpect(jsonPath("$[0].titre").value("Ines Mansour"));
        mvc.perform(get("/api/recherche").param("motCle", "ines").with(ENSEIGNANT1))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/recherche").param("motCle", "ines mansour").with(ETUDIANT1))
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/recherche").param("motCle", "ines")).andExpect(status().isUnauthorized());
    }

    @Test
    void leCalendrierRespecteLesRoles() throws Exception {
        mvc.perform(get("/api/evenements").with(ADMIN)).andExpect(jsonPath("$[0].jour").exists());
        mvc.perform(get("/api/evenements").with(ENSEIGNANT1))
                .andExpect(content().string(containsString("Amine Gharbi")))
                .andExpect(content().string(not(containsString("Ines Mansour"))));
        mvc.perform(get("/api/evenements").param("stageId", stageDe("etudiant2").toString()).with(ETUDIANT1))
                .andExpect(status().isForbidden());
        // étudiant sans stage : calendrier vide
        mvc.perform(get("/api/evenements").with(user("etudiant3").roles("ETUDIANT")))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
