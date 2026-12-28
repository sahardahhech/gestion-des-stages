package spring.stages.metier;

import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Personne;
import spring.stages.model.Stage;

/**
 * Contrôle d'accès aux données à partir de l'utilisateur connecté.
 */
public interface IAccesMetier {

    Etudiant etudiantCourant();

    Enseignant enseignantCourant();

    String usernameCourant();

    // prénom et nom affichés dans les pages ; l'administrateur n'a pas de fiche
    String nomCourant();

    // ADMIN, encadrant de l'étudiant ou étudiant concerné
    void verifierLecture(Stage stage);

    // uniquement l'encadrant de l'étudiant
    void verifierEncadrant(Stage stage);

    boolean estAdmin();

    // fiche de l'étudiant ou de l'enseignant connecté
    Personne personneCourante();

    // la conversation est privée : seulement l'étudiant et son encadrant
    void verifierConversation(Stage stage);

    // conversation avec l'administration : la personne et les administrateurs
    void verifierConversation(Personne personne);
}
