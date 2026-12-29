package spring.stages.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.StageDTO;
import spring.stages.dto.StatDetailDTO;
import spring.stages.exception.AccesRefuseException;
import spring.stages.exception.ConflitException;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Observation;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutStage;
import spring.stages.model.TypeObservation;
import spring.stages.model.User;
import spring.stages.repository.EtudiantRepository;

/**
 * Règles de la couche métier, avec les données de démonstration (base H2).
 * Chaque test est annulé à la fin grâce à @Transactional.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReglesMetierTest {

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private IEnseignantMetier enseignantMetier;

    @Autowired
    private IEntrepriseMetier entrepriseMetier;

    @Autowired
    private ISuiviMetier suiviMetier;

    @Autowired
    private IStatistiqueMetier statistiqueMetier;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Etudiant etudiant(String username) {
        return etudiantRepository.findByUserUsername(username).orElseThrow();
    }

    private Stage saisie(Etudiant etudiant, String debut, String fin) {
        Entreprise entreprise = entrepriseMetier.lister().get(0);
        return new Stage("Sujet", null, LocalDate.parse(debut), LocalDate.parse(fin),
                StatutStage.TERMINE, etudiant, entreprise);
    }

    private Etudiant nouvelEtudiant(String username, String motDePasse, String email, String numero) {
        return new Etudiant("Nom", "Prénom", email, new User(username, motDePasse, true, new ArrayList<>()),
                numero, "Info", "3", null);
    }

    private long etudiants(String critere, String motCle) {
        return etudiantMetier.rechercher(critere, motCle, 0).getTotalElements();
    }

    private long stages(String critere, String motCle) {
        return stageMetier.rechercher(critere, motCle, 0).getTotalElements();
    }

    @Test
    void lesEtudiantsSontFiltresParNomSpecialiteSujetOuSociete() {
        assertEquals(3, etudiants("", ""));
        assertEquals(1, etudiants("nom", "gharbi amine"));
        assertEquals(1, etudiants("nom", " AMINE "));
        assertEquals(2, etudiants("specialite", "informatique"));
        assertEquals(1, etudiants("sujet", "stock"));
        assertEquals(1, etudiants("societe", "logiciels"));
        // le champ choisi est le seul utilisé, sauf si le critère est vide
        assertEquals(0, etudiants("nom", "stock"));
        assertEquals(1, etudiants("", "stock"));
        // « réseau » : la spécialité d'Omar, sans stage, et le sujet d'Ines
        assertEquals(2, etudiants("", "réseau"));
        // les caractères spéciaux de SQL sont cherchés tels quels
        assertEquals(0, etudiants("", "%"));
        assertEquals(0, etudiants("", "_"));
    }

    @Test
    void lesStagesSontFiltresParSujetSocieteOuEtudiant() {
        assertEquals(2, stages("", ""));
        assertEquals(1, stages("sujet", "supervision"));
        assertEquals(1, stages("societe", "logiciels"));
        assertEquals(1, stages("etudiant", "ines mansour"));
        assertEquals(0, stages("societe", "supervision"));
        assertEquals(2, stages("societe", "exemple"));
    }

    @Test
    void unNouveauStageEstEnAttenteAvecSesEtapes() {
        Stage stage = stageMetier.creer(saisie(etudiant("etudiant3"), "2026-01-01", "2026-06-01"));
        assertEquals(StatutStage.EN_ATTENTE, stage.getStatut());
        assertEquals(5, stage.getEtapes().size());
        assertTrue(stage.getEtapes().stream().noneMatch(e -> e.getEcheance().isAfter(stage.getDateFin())));
    }

    @Test
    void changerLesDatesDecaleLesEtapesNonValidees() {
        Long id = stageMetier.creer(saisie(etudiant("etudiant3"), "2026-01-01", "2026-06-01")).getId();
        Etape premiere = stageMetier.consulter(id).getEtapes().iterator().next();
        premiere.setStatut(StatutEtape.VALIDEE);
        LocalDate echeanceValidee = premiere.getEcheance();

        StageDTO saisi = stageMetier.consulterDTO(id);
        saisi.setDateDebut(LocalDate.parse("2026-02-01"));
        saisi.setDateFin(LocalDate.parse("2026-02-11"));
        stageMetier.modifierDTO(id, saisi);

        // 10 jours pour 5 étapes : une étape tous les 2 jours, sauf la première, déjà validée
        assertEquals(List.of(echeanceValidee, LocalDate.parse("2026-02-05"), LocalDate.parse("2026-02-07"),
                LocalDate.parse("2026-02-09"), LocalDate.parse("2026-02-11")),
                stageMetier.consulter(id).getEtapes().stream().map(Etape::getEcheance).toList());
    }

    @Test
    void unSecondStageEstRefuse() {
        Stage second = saisie(etudiant("etudiant1"), "2026-01-01", "2026-06-01");
        assertThrows(ConflitException.class, () -> stageMetier.creer(second));
    }

    @Test
    void lesDatesInverseesSontRefusees() {
        Stage stage = saisie(etudiant("etudiant3"), "2026-06-01", "2026-01-01");
        assertThrows(DonneeInvalideException.class, () -> stageMetier.creer(stage));
    }

    @Test
    void lesDoublonsDePersonneSontRefuses() {
        assertThrows(ConflitException.class,
                () -> etudiantMetier.creer(nouvelEtudiant("admin", "secret1", "a@example.com", "X1")));
        assertThrows(ConflitException.class,
                () -> etudiantMetier.creer(nouvelEtudiant("nouveau", "secret1", "amine.gharbi@example.com", "X1")));
        assertThrows(ConflitException.class,
                () -> etudiantMetier.creer(nouvelEtudiant("nouveau", "secret1", "a@example.com", "etu-001")));
    }

    @Test
    void leMotDePasseEstHacheEtConserveSiVide() {
        Etudiant cree = etudiantMetier.creer(nouvelEtudiant("nouveau", "secret1", "a@example.com", "X1"));
        String hash = cree.getUser().getPassword();
        assertNotEquals("secret1", hash);
        assertTrue(passwordEncoder.matches("secret1", hash));

        Etudiant modif = nouvelEtudiant("nouveau", "", "a@example.com", "X1");
        modif.setId(cree.getId());
        modif.getUser().setActived(false);
        Etudiant modifie = etudiantMetier.modifier(modif);
        assertEquals(hash, modifie.getUser().getPassword());
        assertFalse(modifie.getUser().isActived());
    }

    @Test
    void unEnseignantQuiEncadreNePeutPasEtreSupprime() {
        Long id = etudiant("etudiant1").getEncadrant().getId();
        assertThrows(ConflitException.class, () -> enseignantMetier.supprimer(id));
    }

    @Test
    @WithMockUser(username = "enseignant1", roles = "ENSEIGNANT")
    void lEncadrantValideLesEtapesDeSesEtudiantsSeulement() {
        Etape sienne = etapeEnAttente("etudiant1");
        assertEquals(StatutEtape.VALIDEE, suiviMetier.validerEtape(sienne.getId()).getStatut());
        assertEquals(LocalDate.now(), sienne.getDateValidation());

        Etape autre = etapeEnAttente("etudiant2");
        assertThrows(AccesRefuseException.class, () -> suiviMetier.validerEtape(autre.getId()));
    }

    @Test
    @WithMockUser(username = "etudiant1", roles = "ETUDIANT")
    void lEtudiantNeVoitQueSonStage() {
        assertEquals("etudiant1", stageMetier.monStage().getEtudiant().getUser().getUsername());
        Long autre = etudiant("etudiant2").getStage().getId();
        assertThrows(AccesRefuseException.class, () -> stageMetier.consulterAvecControle(autre));
        assertThrows(AccesRefuseException.class, () -> suiviMetier.livrables(autre));
        assertThrows(AccesRefuseException.class, () -> suiviMetier.ajouterObservation(
                stageMetier.monStage().getId(), new Observation(TypeObservation.OBSERVATION, "x", null, null)));
    }

    @Test
    @WithMockUser(username = "enseignant1", roles = "ENSEIGNANT")
    void lePourcentageSuitLesEtapesValidees() {
        Stage stage = etudiant("etudiant1").getStage();
        assertEquals(20, stage.getPourcentage());
        suiviMetier.validerEtape(etapeEnAttente("etudiant1").getId());
        assertEquals(40, stage.getPourcentage());
        assertEquals(40, stageMetier.consulterDTO(stage.getId()).getPourcentage());
        stage.getEtapes().forEach(e -> suiviMetier.validerEtape(e.getId()));
        assertEquals(100, stage.getPourcentage());
        // un stage sans étape ne provoque pas de division par zéro
        assertEquals(0, new Stage().getPourcentage());
    }

    private Etape etapeEnAttente(String username) {
        return etudiant(username).getStage().getEtapes().stream()
                .filter(e -> e.getStatut() == StatutEtape.EN_ATTENTE).findFirst().orElseThrow();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void lesStatistiquesSuiventLeStatutDuStage() {
        for (StatutStage statut : StatutStage.values()) {
            // même opération que la liste de la page « Statuts »
            StageDTO stage = stageMetier.listerDTO().get(0);
            stage.setStatut(statut);
            stageMetier.modifierDTO(stage.getId(), stage);

            long[] attendu = new long[3];
            stageMetier.listerDTO().forEach(s -> attendu[s.getStatut().ordinal()]++);
            for (int i = 0; i < 3; i++) {
                assertEquals(attendu[i], statistiqueMetier.parStatut().get(i).getNombre());
            }
            // les points (entreprises et enseignants) donnent les mêmes totaux que le cercle
            assertEquals(attendu[0], statistiqueMetier.parEntreprise().stream().mapToLong(StatDetailDTO::getEnAttente).sum());
            assertEquals(attendu[1], statistiqueMetier.parEntreprise().stream().mapToLong(StatDetailDTO::getEnCours).sum());
            assertEquals(attendu[2], statistiqueMetier.parEnseignant().stream().mapToLong(StatDetailDTO::getTermines).sum());
        }
    }

    @Test
    void leTempsDuStageEstCalculeDepuisLesDates() {
        LocalDate jour = LocalDate.now();
        Stage enCours = new Stage("Sujet", null, jour.minusDays(5), jour.plusDays(4), StatutStage.EN_COURS, null, null);
        assertEquals(10, enCours.getDuree());
        assertEquals(5, enCours.getJoursRestants());
        assertEquals(50, enCours.getTempsEcoule());

        Stage futur = new Stage("Sujet", null, jour.plusDays(1), jour.plusDays(10), StatutStage.EN_ATTENTE, null, null);
        assertEquals(10, futur.getJoursRestants());
        assertEquals(0, futur.getTempsEcoule());

        Stage passe = new Stage("Sujet", null, jour.minusDays(10), jour.minusDays(1), StatutStage.TERMINE, null, null);
        assertEquals(0, passe.getJoursRestants());
        assertEquals(100, passe.getTempsEcoule());
    }
}
