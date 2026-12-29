package spring.stages.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtudiantRepository;

/**
 * API REST des entreprises : opérations CRUD et codes HTTP des erreurs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EntrepriseRESTTest {

    private static final String URL = "/api/entreprises";
    private static final String JSON = "{\"raisonSociale\":\"%s\",\"secteur\":\"Informatique\","
            + "\"adresse\":\"3 rue du Test, Sfax\",\"email\":\"%s\",\"telephone\":\"70000003\"}";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    private ResultActions envoyer(MockHttpServletRequestBuilder requete, String json) throws Exception {
        return mvc.perform(requete.with(user("admin").roles("ADMIN")).with(csrf().asHeader())
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private Long nouvelleEntreprise() {
        return entrepriseRepository.save(new Entreprise("Avant", "Réseaux", "1 rue du Test, Tunis",
                "avant@example.com", "70000001")).getId();
    }

    @Test
    void uneEntrepriseEstCreeePuisLue() throws Exception {
        long avant = entrepriseRepository.count();
        envoyer(post(URL), JSON.formatted("Nouvelle", "contact@example.com")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber()).andExpect(jsonPath("$.raisonSociale").value("Nouvelle"));
        mvc.perform(get(URL).with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(avant + 1));
    }

    @Test
    void laModificationGardeLeMemeIdentifiant() throws Exception {
        Long id = nouvelleEntreprise();
        envoyer(put(URL + "/{id}", id), JSON.formatted("Après", "apres@example.com")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id)).andExpect(jsonPath("$.raisonSociale").value("Après"));
        mvc.perform(get(URL + "/{id}", id).with(user("admin").roles("ADMIN")))
                .andExpect(jsonPath("$.email").value("apres@example.com"));
    }

    @Test
    void uneSaisieInvalideEstRefuseeAvecSesErreurs() throws Exception {
        envoyer(post(URL), JSON.formatted("", "faux")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400)).andExpect(jsonPath("$.erreurs.length()").value(2))
                .andExpect(jsonPath("$.erreurs[0]").value("email : Adresse email invalide"))
                .andExpect(jsonPath("$.erreurs[1]").value("raisonSociale : La raison sociale est obligatoire"));
        envoyer(post(URL), "{ json incomplet").andExpect(status().isBadRequest());
    }

    @Test
    void uneEntrepriseInconnueRenvoie404() throws Exception {
        mvc.perform(get(URL + "/999999").with(user("admin").roles("ADMIN"))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
        envoyer(put(URL + "/999999"), JSON.formatted("Nouvelle", "contact@example.com"))
                .andExpect(status().isNotFound());
        envoyer(delete(URL + "/999999"), "").andExpect(status().isNotFound());
    }

    @Test
    void seuleUneEntrepriseSansStageEstSupprimee() throws Exception {
        Long sansStage = nouvelleEntreprise();
        envoyer(delete(URL + "/{id}", sansStage), "").andExpect(status().isNoContent());
        mvc.perform(get(URL + "/{id}", sansStage).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());

        Long avecStage = etudiantRepository.findByUserUsername("etudiant1").orElseThrow()
                .getStage().getEntreprise().getId();
        envoyer(delete(URL + "/{id}", avecStage), "").andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }
}
