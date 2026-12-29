package spring.stages;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.metier.IEnseignantMetier;
import spring.stages.metier.IEntrepriseMetier;
import spring.stages.metier.IEtudiantMetier;
import spring.stages.metier.INotificationMetier;
import spring.stages.metier.IStageMetier;
import spring.stages.model.Avancement;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Message;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Role;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutStage;
import spring.stages.model.TypeNotification;
import spring.stages.model.TypeObservation;
import spring.stages.model.User;
import spring.stages.repository.RoleRepository;
import spring.stages.repository.UserRepository;

/**
 * Données de démonstration, insérées au démarrage seulement si la base est vide.
 */
@Component
public class DonneesDemo implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IEnseignantMetier enseignantMetier;

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private IEntrepriseMetier entrepriseMetier;

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private INotificationMetier notificationMetier;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        Role admin = roleRepository.save(new Role("ADMIN", "Administrateur pédagogique"));
        roleRepository.save(new Role("ENSEIGNANT", "Enseignant encadrant"));
        roleRepository.save(new Role("ETUDIANT", "Étudiant stagiaire"));
        userRepository.save(new User("admin", passwordEncoder.encode("admin123"), true,
                new ArrayList<>(List.of(admin))));

        Enseignant e1 = enseignantMetier.creer(new Enseignant("Ben Salah", "Karim", "karim.bensalah@example.com",
                compte("enseignant1", "enseignant123"), "Génie logiciel", "Maître assistant"));
        Enseignant e2 = enseignantMetier.creer(new Enseignant("Trabelsi", "Leila", "leila.trabelsi@example.com",
                compte("enseignant2", "enseignant123"), "Réseaux", "Professeur"));

        Etudiant s1 = etudiantMetier.creer(new Etudiant("Gharbi", "Amine", "amine.gharbi@example.com",
                compte("etudiant1", "etudiant123"), "ETU-001", "Génie informatique", "3e année", e1));
        Etudiant s2 = etudiantMetier.creer(new Etudiant("Mansour", "Ines", "ines.mansour@example.com",
                compte("etudiant2", "etudiant123"), "ETU-002", "Génie informatique", "3e année", e2));
        etudiantMetier.creer(new Etudiant("Jaziri", "Omar", "omar.jaziri@example.com",
                compte("etudiant3", "etudiant123"), "ETU-003", "Réseaux", "2e année", null));

        Entreprise p1 = entrepriseMetier.creer(new Entreprise("Exemple Logiciels", "Informatique",
                "1 rue de la Démo, Sfax", "contact@logiciels.example.com", "+216 70 000 001"));
        Entreprise p2 = entrepriseMetier.creer(new Entreprise("Exemple Télécom", "Télécommunications",
                "2 avenue du Test, Tunis", "contact@telecom.example.com", "+216 70 000 002"));

        LocalDate aujourdhui = LocalDate.now();
        Stage stage = stageMetier.creer(new Stage("Application web de gestion de stock",
                "Conception et réalisation d'une application Spring Boot.", aujourdhui.minusDays(30),
                aujourdhui.plusDays(60), StatutStage.EN_ATTENTE, s1, p1));
        stage.setStatut(StatutStage.EN_COURS);
        completerSuivi(stage, aujourdhui);
        ajouterMessages(stage, e1.getUser(), s1.getUser());

        stageMetier.creer(new Stage("Supervision d'un réseau d'entreprise",
                "Mise en place d'un outil de supervision.", aujourdhui.plusDays(15),
                aujourdhui.plusDays(100), StatutStage.EN_ATTENTE, s2, p2));
    }

    private User compte(String username, String motDePasse) {
        return new User(username, motDePasse, true, new ArrayList<>());
    }

    private void ajouterMessages(Stage stage, User encadrant, User etudiant) {
        LocalDateTime maintenant = LocalDateTime.now();
        ajouterMessage(stage, encadrant, maintenant.minusDays(3), true,
                "Bonjour Amine, vos diagrammes sont clairs. Pensez à ajouter la séquence de connexion.");
        ajouterMessage(stage, etudiant, maintenant.minusDays(2), true,
                "Bonjour, c'est noté. Je vous l'envoie avant la réunion.");
        ajouterMessage(stage, encadrant, maintenant.minusHours(1), false,
                "Parfait. Préparez aussi une courte démonstration pour la revue.");
        notificationMetier.notifierEtudiant(stage, TypeNotification.MESSAGE, "Nouveau message de Karim Ben Salah");
        notificationMetier.notifierEncadrant(stage, TypeNotification.AVANCEMENT,
                "Amine Gharbi a déclaré un avancement : Diagrammes UML terminés");
    }

    private void ajouterMessage(Stage stage, User auteur, LocalDateTime date, boolean lu, String contenu) {
        Message message = new Message(contenu, date, auteur, stage);
        message.setLu(lu);
        stage.getMessages().add(message);
    }

    // enregistré automatiquement par la cascade de Stage
    private void completerSuivi(Stage stage, LocalDate jour) {
        Etape premiere = stage.getEtapes().iterator().next();
        premiere.setStatut(StatutEtape.VALIDEE);
        premiere.setDateValidation(jour.minusDays(12));

        stage.getReunions().add(new Reunion(jour.minusDays(12).atTime(10, 0), "Salle B12",
                "Validation du cahier des charges", "Cahier des charges accepté.", stage));
        stage.getReunions().add(new Reunion(jour.plusDays(7).atTime(14, 30), "En ligne",
                "Revue de la conception", null, stage));
        stage.getObservations().add(new Observation(TypeObservation.OBSERVATION,
                "Bon démarrage, le besoin est bien compris.", jour.minusDays(12), stage));
        stage.getObservations().add(new Observation(TypeObservation.RECOMMANDATION,
                "Commencer les tests dès les premières fonctionnalités.", jour.minusDays(5), stage));
        stage.getAvancements().add(new Avancement(jour.minusDays(14), "Cahier des charges rédigé", 0, stage));
        stage.getAvancements().add(new Avancement(jour.minusDays(3), "Diagrammes UML terminés", 20, stage));
        stage.getLivrables().add(new Livrable("Cahier des charges", "Version validée",
                "https://example.com/cahier-des-charges.pdf", jour.minusDays(13), stage));
    }
}
