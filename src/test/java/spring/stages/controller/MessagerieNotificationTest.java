package spring.stages.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.MessageRepository;
import spring.stages.repository.NotificationRepository;

/**
 * Première page, messagerie et notifications : fonctionnement et confidentialité.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MessagerieNotificationTest {

    private static final RequestPostProcessor ADMIN = user("admin").roles("ADMIN");
    private static final RequestPostProcessor ENSEIGNANT1 = user("enseignant1").roles("ENSEIGNANT");
    private static final RequestPostProcessor ENSEIGNANT2 = user("enseignant2").roles("ENSEIGNANT");
    private static final RequestPostProcessor ETUDIANT1 = user("etudiant1").roles("ETUDIANT");
    private static final RequestPostProcessor ETUDIANT2 = user("etudiant2").roles("ETUDIANT");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EntityManager entityManager;

    private Stage stage;
    private String cle; // conversation du stage

    @BeforeEach
    void partirDeZero() {
        messageRepository.deleteAll();
        notificationRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
        stage = etudiant("etudiant1").getStage();
        cle = "stage-" + stage.getId();
    }

    private Etudiant etudiant(String username) {
        return etudiantRepository.findByUserUsername(username).orElseThrow();
    }

    private ResultActions envoyer(RequestPostProcessor auteur, String contenu) throws Exception {
        return envoyer(auteur, cle, contenu);
    }

    private ResultActions envoyer(RequestPostProcessor auteur, String cle, String contenu) throws Exception {
        return mvc.perform(post("/api/messages/{cle}", cle).with(auteur).with(csrf().asHeader())
                .contentType(MediaType.APPLICATION_JSON).content("{\"contenu\":\"" + contenu + "\"}"));
    }

    private void verifierNombres(RequestPostProcessor lecteur, int notifications, int messages) throws Exception {
        mvc.perform(get("/api/notifications/nombre").with(lecteur)).andExpect(status().isOk())
                .andExpect(jsonPath("$.notifications").value(notifications))
                .andExpect(jsonPath("$.messages").value(messages));
    }

    private ResultActions formulaire(MockHttpServletRequestBuilder requete, RequestPostProcessor auteur)
            throws Exception {
        return mvc.perform(requete.with(auteur).with(csrf())).andExpect(status().is3xxRedirection());
    }

    @Test
    void laPremierePageEstPublique() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("bienvenue"))
                .andExpect(content().string(containsString("Se connecter")));
        mvc.perform(get("/").with(ETUDIANT1)).andExpect(content().string(containsString("Ouvrir mon espace")));
    }

    @Test
    void unMessageArriveEtDevientLu() throws Exception {
        envoyer(ETUDIANT1, "Bonjour").andExpect(status().isCreated())
                .andExpect(jsonPath("$.deMoi").value(true)).andExpect(jsonPath("$.lu").value(false));
        envoyer(ETUDIANT1, "Une question").andExpect(status().isCreated());

        // deux messages à la suite, une seule notification
        verifierNombres(ENSEIGNANT1, 1, 2);
        verifierNombres(ETUDIANT1, 0, 0);
        verifierNombres(ENSEIGNANT2, 0, 0);
        mvc.perform(get("/api/messages").with(ENSEIGNANT1))
                .andExpect(jsonPath("$[0].dernierMessage").value("Une question"))
                .andExpect(jsonPath("$[0].nonLus").value(2));

        mvc.perform(get("/messages/index").param("conversation", cle).with(ENSEIGNANT1))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Une question")));
        verifierNombres(ENSEIGNANT1, 0, 0);
        mvc.perform(get("/api/messages/{cle}", cle).with(ETUDIANT1))
                .andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].lu").value(true));
    }

    @Test
    void uneConversationEstPrivee() throws Exception {
        envoyer(ETUDIANT1, "Secret").andExpect(status().isCreated());
        for (RequestPostProcessor autre : new RequestPostProcessor[] { ADMIN, ENSEIGNANT2, ETUDIANT2 }) {
            mvc.perform(get("/api/messages/{cle}", cle).with(autre)).andExpect(status().isForbidden());
            mvc.perform(get("/messages/index").param("conversation", cle).with(autre))
                    .andExpect(status().isForbidden()).andExpect(content().string(not(containsString("Secret"))));
            mvc.perform(put("/api/messages/{cle}/lecture", cle).with(autre).with(csrf().asHeader()))
                    .andExpect(status().isForbidden());
            mvc.perform(post("/messages/envoyer").param("conversation", cle)
                    .param("contenu", "x").with(autre).with(csrf())).andExpect(status().isForbidden());
            envoyer(autre, "x").andExpect(status().isForbidden());
        }
        assertEquals(1, messageRepository.count());
        mvc.perform(get("/api/messages")).andExpect(status().isUnauthorized());
        mvc.perform(get("/notifications/index")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void unMessageVideTropLongOuSansEncadrantEstRefuse() throws Exception {
        envoyer(ETUDIANT1, "   ").andExpect(status().isBadRequest());
        envoyer(ETUDIANT1, "a".repeat(1001)).andExpect(status().isBadRequest());
        formulaire(post("/messages/envoyer").param("conversation", cle).param("contenu", " "),
                ETUDIANT1);
        etudiant("etudiant1").setEncadrant(null);
        envoyer(ETUDIANT1, "Bonjour").andExpect(status().isBadRequest());
        assertEquals(0, messageRepository.count());
    }

    @Test
    void lesActionsDuSuiviNotifientLaBonnePersonne() throws Exception {
        String id = stage.getId().toString();
        formulaire(post("/reunions/save").param("stage.id", id).param("stageId", id).param("date", "2030-05-02T10:00")
                .param("lieu", "Salle 4").param("ordreDuJour", "Point"), ENSEIGNANT1);
        mvc.perform(get("/api/notifications").with(ETUDIANT1)).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("REUNION"))
                .andExpect(jsonPath("$[0].texte").value("Nouvelle réunion le 02/05/2030 à 10:00, Salle 4"));

        formulaire(post("/avancements/save").param("date", "2026-01-05").param("description", "Test")
                .param("pourcentage", "60"), ETUDIANT1);
        verifierNombres(ENSEIGNANT1, 1, 0);

        // dernière étape validée : l'administrateur est prévenu
        stage.getEtapes().forEach(e -> e.setStatut(StatutEtape.VALIDEE));
        Long derniere = stage.getEtapes().iterator().next().getId();
        stage.getEtapes().iterator().next().setStatut(StatutEtape.EN_ATTENTE);
        verifierNombres(ADMIN, 0, 0);
        mvc.perform(put("/api/etapes/{id}/validation", derniere).with(ENSEIGNANT1).with(csrf().asHeader()))
                .andExpect(status().isOk());
        verifierNombres(ADMIN, 1, 0);
        verifierNombres(ETUDIANT1, 2, 0);
    }

    @Test
    void chacunNeLitQueSesNotifications() throws Exception {
        envoyer(ETUDIANT1, "Bonjour");
        Long id = notificationRepository.findAll().get(0).getId();
        mvc.perform(put("/api/notifications/{id}/lecture", id).with(ETUDIANT1).with(csrf().asHeader()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/notifications/ouvrir").param("id", id.toString()).with(ADMIN).with(csrf()))
                .andExpect(status().isForbidden());
        verifierNombres(ENSEIGNANT1, 1, 1);
        formulaire(post("/notifications/ouvrir").param("id", id.toString()), ENSEIGNANT1)
                .andExpect(redirectedUrl("/messages/index?conversation=" + cle));
        verifierNombres(ENSEIGNANT1, 0, 1);

        mvc.perform(get("/notifications/index").with(ENSEIGNANT1))
                .andExpect(content().string(containsString("Nouveau message de Amine Gharbi")));
    }

    @Test
    void unCompteAvecDesMessagesPeutEtreSupprime() throws Exception {
        envoyer(ETUDIANT1, "Bonjour");
        envoyer(ENSEIGNANT1, "Bonjour Amine");
        Etudiant etudiant = etudiant("etudiant1");
        Long idEtudiant = etudiant.getId();
        Long idEncadrant = etudiant.getEncadrant().getId();

        // l'ancien encadrant garde des messages dans la conversation
        etudiantRepository.findByEncadrantIdOrderByNom(idEncadrant).forEach(e -> e.setEncadrant(null));
        entityManager.flush();
        entityManager.clear();
        mvc.perform(delete("/api/enseignants/{id}", idEncadrant).with(ADMIN).with(csrf().asHeader()))
                .andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();
        assertEquals(1, messageRepository.count());

        mvc.perform(delete("/api/etudiants/{id}", idEtudiant).with(ADMIN).with(csrf().asHeader()))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(0, messageRepository.count());
        assertTrue(notificationRepository.findAll().isEmpty());
    }

    // ----- administration

    @Test
    void lAdministrateurEtLesPersonnesSEcrivent() throws Exception {
        Etudiant etudiant = etudiant("etudiant1");
        for (RequestPostProcessor personne : new RequestPostProcessor[] { ETUDIANT1, ENSEIGNANT1 }) {
            Long id = personne == ETUDIANT1 ? etudiant.getId() : etudiant.getEncadrant().getId();
            String administration = "personne-" + id;
            envoyer(ADMIN, administration, "Bonjour").andExpect(status().isCreated())
                    .andExpect(jsonPath("$.auteurNom").value("Administration"));
            verifierNombres(personne, 1, 1);
            mvc.perform(get("/messages/index").param("conversation", administration).with(personne))
                    .andExpect(status().isOk()).andExpect(content().string(containsString("Bonjour")));
            verifierNombres(personne, 0, 0);
            envoyer(personne, administration, "Merci").andExpect(status().isCreated());
            verifierNombres(ADMIN, 1, 1);
            mvc.perform(put("/api/messages/{cle}/lecture", administration).with(ADMIN).with(csrf().asHeader()))
                    .andExpect(status().is2xxSuccessful());
            verifierNombres(ADMIN, 0, 0);
        }
        // les autres ne lisent pas la conversation, une clé inconnue est refusée
        String administration = "personne-" + etudiant.getId();
        for (RequestPostProcessor autre : new RequestPostProcessor[] { ENSEIGNANT1, ETUDIANT2 }) {
            mvc.perform(get("/api/messages/{cle}", administration).with(autre)).andExpect(status().isForbidden());
            envoyer(autre, administration, "x").andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/messages/{cle}", "autre").with(ADMIN)).andExpect(status().isNotFound());

        // supprimer l'étudiant supprime aussi les messages reçus de l'administration
        mvc.perform(delete("/api/etudiants/{id}", etudiant.getId()).with(ADMIN).with(csrf().asHeader()))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(2, messageRepository.count());
    }

    @Test
    void chacunNotifieSeulementLesPersonnesPrevues() throws Exception {
        MockHttpServletRequestBuilder tous = post("/notifications/envoyer").param("destinataire", "tous")
                .param("texte", "Fermeture vendredi");
        formulaire(tous, ADMIN);
        verifierNombres(ETUDIANT1, 1, 0);
        verifierNombres(ENSEIGNANT2, 1, 0);
        mvc.perform(get("/api/notifications").with(ETUDIANT1))
                .andExpect(jsonPath("$[0].texte").value("Administration : Fermeture vendredi"));

        formulaire(post("/notifications/envoyer").param("destinataire", "administration").param("texte", "Bonjour"),
                ETUDIANT1);
        formulaire(post("/notifications/envoyer").param("destinataire", "mes-etudiants").param("texte", "Rapport"),
                ENSEIGNANT1);
        verifierNombres(ADMIN, 1, 0);
        verifierNombres(ETUDIANT1, 2, 0);
        verifierNombres(ETUDIANT2, 1, 0);

        mvc.perform(post("/notifications/envoyer").param("destinataire", "tous").param("texte", "x")
                .with(ETUDIANT1).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/notifications/envoyer").param("destinataire", "personne-" + etudiant("etudiant2").getId())
                .param("texte", "x").with(ENSEIGNANT1).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/notifications/envoyer").param("destinataire", "tous").param("texte", " ")
                .with(ADMIN).with(csrf())).andExpect(status().isOk()).andExpect(view().name("notifications/form"));
    }
}
