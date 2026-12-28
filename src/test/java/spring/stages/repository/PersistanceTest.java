package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Personne;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;
import spring.stages.model.User;

/**
 * Tests de persistance : héritage, relations, cascades et méthodes requêtes (base H2).
 */
@DataJpaTest
class PersistanceTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private PersonneRepository personneRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtapeRepository etapeRepository;

    @Autowired
    private UserRepository userRepository;

    private Enseignant enseignant;
    private Etudiant etudiant;
    private Entreprise entreprise;
    private Stage stage;

    @BeforeEach
    void preparer() {
        enseignant = em.persist(new Enseignant("Prof", "Un", "prof@example.com", compte("prof"), "Java", "Assistant"));
        etudiant = em.persist(new Etudiant("Durand", "Lina", "lina@example.com", compte("lina"),
                "N1", "Info", "3", enseignant));
        entreprise = em.persist(new Entreprise("Société", "Info", "Rue", "s@example.com", "12345678"));
        stage = nouveauStage(etudiant);
        stage.getEtapes().add(new Etape("Début", 1, LocalDate.of(2026, 2, 1), stage));
        em.persist(stage);
        em.flush();
        // vider le contexte : les lectures suivantes viennent vraiment de la base
        em.clear();
    }

    private User compte(String username) {
        return new User(username, "hash", true, new ArrayList<>());
    }

    private Stage nouveauStage(Etudiant e) {
        return new Stage("Sujet Java", null, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 1),
                StatutStage.EN_COURS, e, entreprise);
    }

    @Test
    void lHeritageRetrouveLaBonneSousClasse() {
        Personne p = personneRepository.findByEmailIgnoreCase("LINA@example.com").orElseThrow();
        assertInstanceOf(Etudiant.class, p);
        assertEquals("Prof", ((Etudiant) p).getEncadrant().getNom());
    }

    @Test
    void laRechercheIgnoreLaCasse() {
        assertEquals(1, etudiantRepository
                .rechercher("nom", "%dur%", PageRequest.of(0, 6)).getTotalElements());
        assertEquals(0, etudiantRepository
                .rechercher("nom", "%xyz%", PageRequest.of(0, 6)).getTotalElements());
    }

    @Test
    void supprimerUnEtudiantSupprimeCompteStageEtSuivi() {
        etudiantRepository.deleteById(etudiant.getId());
        em.flush();
        assertEquals(0, stageRepository.count());
        assertEquals(0, etapeRepository.count());
        assertTrue(userRepository.findById("lina").isEmpty());
        // l'enseignant et l'entreprise sont conservés
        assertTrue(userRepository.existsById("prof"));
        assertEquals(1, entrepriseRepository.count());
    }

    @Test
    void laBaseRefuseUnSecondStage() {
        Stage second = nouveauStage(etudiantRepository.findById(etudiant.getId()).orElseThrow());
        assertThrows(DataIntegrityViolationException.class, () -> stageRepository.saveAndFlush(second));
    }

    @Test
    void laBaseRefuseDeSupprimerUneEntrepriseAvecStage() {
        entrepriseRepository.deleteById(entreprise.getId());
        assertThrows(DataIntegrityViolationException.class, () -> entrepriseRepository.flush());
    }

    @Test
    void lesComptagesSontCorrects() {
        assertEquals(1, stageRepository.countByStatut(StatutStage.EN_COURS));
        assertEquals(0, stageRepository.countByStatut(StatutStage.TERMINE));
        assertEquals(1L, stageRepository.compterParEntreprise().get(0)[2]);
        assertEquals(1L, stageRepository.compterParEnseignant().get(0)[3]);
        assertEquals(0, stageRepository.countByEtudiantEncadrantIsNullAndStatut(StatutStage.EN_COURS));
        assertTrue(etudiantRepository.findSansStage().isEmpty());
    }
}
