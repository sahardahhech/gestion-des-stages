package spring.stages.metier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import spring.stages.exception.AccesRefuseException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Personne;
import spring.stages.model.Stage;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.PersonneRepository;

@Service
public class AccesMetierImpl implements IAccesMetier {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private PersonneRepository personneRepository;

    @Override
    public Etudiant etudiantCourant() {
        return etudiantRepository.findByUserUsername(usernameCourant())
                .orElseThrow(() -> new AccesRefuseException("Cet espace est réservé aux étudiants"));
    }

    @Override
    public Enseignant enseignantCourant() {
        return enseignantRepository.findByUserUsername(usernameCourant())
                .orElseThrow(() -> new AccesRefuseException("Cet espace est réservé aux enseignants"));
    }

    @Override
    public void verifierLecture(Stage stage) {
        if (!estAdmin() && !estLeStagiaire(stage) && !estEncadrant(stage)) {
            throw new AccesRefuseException("Vous n'avez pas accès à ce stage");
        }
    }

    @Override
    public void verifierEncadrant(Stage stage) {
        if (!estEncadrant(stage)) {
            throw new AccesRefuseException("Seul l'encadrant de l'étudiant peut faire cette action");
        }
    }

    @Override
    public void verifierConversation(Stage stage) {
        if (!estLeStagiaire(stage) && !estEncadrant(stage)) {
            throw new AccesRefuseException("Vous n'avez pas accès à cette conversation");
        }
    }

    @Override
    public void verifierConversation(Personne personne) {
        if (!estAdmin() && !personne.getUser().getUsername().equals(usernameCourant())) {
            throw new AccesRefuseException("Vous n'avez pas accès à cette conversation");
        }
    }

    @Override
    public Personne personneCourante() {
        return personneRepository.findByUserUsername(usernameCourant())
                .orElseThrow(() -> new AccesRefuseException("Ce compte n'a pas de fiche"));
    }

    private boolean estLeStagiaire(Stage stage) {
        return stage.getEtudiant().getUser().getUsername().equals(usernameCourant());
    }

    private boolean estEncadrant(Stage stage) {
        Enseignant encadrant = stage.getEtudiant().getEncadrant();
        return encadrant != null && encadrant.getUser().getUsername().equals(usernameCourant());
    }

    @Override
    public boolean estAdmin() {
        return authentification().getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    @Override
    public String usernameCourant() {
        return authentification().getName();
    }

    @Override
    public String nomCourant() {
        return personneRepository.findByUserUsername(usernameCourant()).map(Personne::getNomComplet)
                .orElse("Administrateur");
    }

    private Authentication authentification() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new AccesRefuseException("Vous devez être connecté");
        }
        return auth;
    }
}
