package spring.stages.metier;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import spring.stages.exception.ConflitException;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.model.Personne;
import spring.stages.model.Role;
import spring.stages.model.User;
import spring.stages.repository.MessageRepository;
import spring.stages.repository.NotificationRepository;
import spring.stages.repository.PersonneRepository;
import spring.stages.repository.RoleRepository;
import spring.stages.repository.UserRepository;

@Service
public class CompteMetierImpl implements ICompteMetier {

    private static final int TAILLE_MIN = 6;
    // BCrypt ne prend pas en compte plus de 72 octets
    private static final int TAILLE_MAX = 72;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PersonneRepository personneRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public User preparerNouveauCompte(User saisi, String role) {
        if (saisi == null || saisi.getUsername() == null) {
            throw new DonneeInvalideException("user.username", "Le nom d'utilisateur est obligatoire");
        }
        String username = saisi.getUsername().trim();
        if (userRepository.existsById(username)) {
            throw new ConflitException("user.username", "Ce nom d'utilisateur est déjà utilisé");
        }
        verifierMotDePasse(saisi.getPassword());
        Role r = roleRepository.findById(role)
                .orElseGet(() -> roleRepository.save(new Role(role, role)));
        return new User(username, passwordEncoder.encode(saisi.getPassword()), saisi.isActived(),
                new ArrayList<>(List.of(r)));
    }

    @Override
    public void modifierCompte(User existant, User saisi) {
        if (saisi == null) {
            return;
        }
        String motDePasse = saisi.getPassword();
        if (motDePasse != null && !motDePasse.isEmpty()) {
            verifierMotDePasse(motDePasse);
            existant.setPassword(passwordEncoder.encode(motDePasse));
        }
        existant.setActived(saisi.isActived());
    }

    @Override
    public void verifierEmail(String email, Long idPersonne) {
        personneRepository.findByEmailIgnoreCase(email).ifPresent(p -> {
            if (!p.getId().equals(idPersonne)) {
                throw new ConflitException("email", "Cet email est déjà utilisé");
            }
        });
    }

    @Override
    public void supprimerEchanges(Personne personne) {
        String username = personne.getUser().getUsername();
        messageRepository.deleteByPersonneId(personne.getId());
        messageRepository.deleteByAuteurUsername(username);
        notificationRepository.deleteByDestinataireUsername(username);
    }

    private void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < TAILLE_MIN
                || motDePasse.getBytes(StandardCharsets.UTF_8).length > TAILLE_MAX) {
            throw new DonneeInvalideException("user.password",
                    "Le mot de passe doit contenir entre 6 et 72 caractères");
        }
    }
}
