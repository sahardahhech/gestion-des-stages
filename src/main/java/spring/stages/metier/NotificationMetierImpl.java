package spring.stages.metier;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.CompteursDTO;
import spring.stages.dto.NotificationDTO;
import spring.stages.exception.AccesRefuseException;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Notification;
import spring.stages.model.Personne;
import spring.stages.model.Stage;
import spring.stages.model.TypeNotification;
import spring.stages.model.User;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.MessageRepository;
import spring.stages.repository.NotificationRepository;
import spring.stages.repository.PersonneRepository;
import spring.stages.repository.UserRepository;

@Service
@Transactional
public class NotificationMetierImpl implements INotificationMetier {

    private static final int TAILLE_TEXTE = 300;

    // le nom de l'auteur est ajouté devant
    private static final int TAILLE_INFORMATION = 250;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PersonneRepository personneRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private IAccesMetier accesMetier;

    // ----- création

    @Override
    public void notifierEtudiant(Stage stage, TypeNotification type, String texte) {
        notifier(stage, type, texte, stage.getEtudiant().getUser(), null);
    }

    @Override
    public void notifierEncadrant(Stage stage, TypeNotification type, String texte) {
        Enseignant encadrant = stage.getEtudiant().getEncadrant();
        if (encadrant != null) {
            notifier(stage, type, texte, encadrant.getUser(), null);
        }
    }

    @Override
    public void notifierAdministrateurs(Stage stage, TypeNotification type, String texte) {
        userRepository.findByRolesRole("ADMIN").forEach(admin -> notifier(stage, type, texte, admin, null));
    }

    // sans lien, la notification ouvre le suivi du stage
    private void notifier(Stage stage, TypeNotification type, String texte, User destinataire, String lien) {
        String court = texte.length() > TAILLE_TEXTE ? texte.substring(0, TAILLE_TEXTE - 1) + "…" : texte;
        notificationRepository.save(new Notification(type, court, LocalDateTime.now(), destinataire, stage, lien));
    }

    @Override
    public void notifierMessage(User destinataire, Stage stage, String texte, String lien) {
        // plusieurs messages à la suite ne donnent qu'une notification
        if (messagesNonLus(destinataire.getUsername(), stage, lien).isEmpty()) {
            notifier(stage, TypeNotification.MESSAGE, texte, destinataire, lien);
        }
    }

    // ----- information écrite par l'utilisateur connecté

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> destinataires() {
        Map<String, String> choix = new LinkedHashMap<>();
        if (accesMetier.estAdmin()) {
            choix.put("tous", "Tous les étudiants et enseignants");
            choix.put("etudiants", "Tous les étudiants");
            choix.put("enseignants", "Tous les enseignants");
            personneRepository.findAll(Sort.by("nom", "prenom"))
                    .forEach(p -> choix.put("personne-" + p.getId(), p.getNomComplet()));
            return choix;
        }
        choix.put("administration", "Administration");
        if (accesMetier.personneCourante() instanceof Etudiant etudiant) {
            if (etudiant.getEncadrant() != null) {
                choix.put("encadrant", etudiant.getEncadrant().getNomComplet() + " (encadrant)");
            }
        } else {
            choix.put("mes-etudiants", "Tous mes étudiants");
            etudiantRepository.findByEncadrantIdOrderByNom(accesMetier.enseignantCourant().getId())
                    .forEach(e -> choix.put("personne-" + e.getId(), e.getNomComplet()));
        }
        return choix;
    }

    @Override
    public int envoyerInformation(String destinataire, String texte) {
        if (texte == null || texte.isBlank()) {
            throw new DonneeInvalideException("texte", "Le texte est vide");
        }
        if (texte.length() > TAILLE_INFORMATION) {
            throw new DonneeInvalideException("texte", "250 caractères au maximum");
        }
        // un choix absent de la liste est refusé : chacun n'écrit qu'aux personnes prévues pour son rôle
        if (!destinataires().containsKey(destinataire)) {
            throw new AccesRefuseException("Vous ne pouvez pas écrire à ce destinataire");
        }
        String signature = accesMetier.estAdmin() ? "Administration" : accesMetier.nomCourant();
        List<User> comptes = comptes(destinataire);
        comptes.forEach(compte -> notifier(null, TypeNotification.INFORMATION, signature + " : " + texte.trim(),
                compte, "/notifications/index"));
        return comptes.size();
    }

    private List<User> comptes(String destinataire) {
        return switch (destinataire) {
        case "tous" -> personneRepository.findAll().stream().map(Personne::getUser).toList();
        case "etudiants" -> etudiantRepository.findAll().stream().map(Personne::getUser).toList();
        case "enseignants" -> enseignantRepository.findAll().stream().map(Personne::getUser).toList();
        case "administration" -> userRepository.findByRolesRole("ADMIN");
        case "encadrant" -> List.of(accesMetier.etudiantCourant().getEncadrant().getUser());
        case "mes-etudiants" -> etudiantRepository
                .findByEncadrantIdOrderByNom(accesMetier.enseignantCourant().getId()).stream()
                .map(Personne::getUser).toList();
        default -> personneRepository.findById(Long.valueOf(destinataire.substring("personne-".length()))).stream()
                .map(Personne::getUser).toList();
        };
    }

    private List<Notification> messagesNonLus(String username, Stage stage, String lien) {
        if (stage == null) {
            return notificationRepository.findByDestinataireUsernameAndLienAndTypeAndLueFalse(username, lien,
                    TypeNotification.MESSAGE);
        }
        return notificationRepository.findByDestinataireUsernameAndStageIdAndTypeAndLueFalse(username,
                stage.getId(), TypeNotification.MESSAGE);
    }

    // ----- utilisateur connecté

    @Override
    @Transactional(readOnly = true)
    public List<Notification> mesNotifications() {
        return notificationRepository.findTop50ByDestinataireUsernameOrderByDateDescIdDesc(
                accesMetier.usernameCourant());
    }

    @Override
    public Notification lire(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Notification introuvable"));
        if (!notification.getDestinataire().getUsername().equals(accesMetier.usernameCourant())) {
            throw new AccesRefuseException("Cette notification ne vous est pas destinée");
        }
        notification.setLue(true);
        return notification;
    }

    @Override
    public void toutLire() {
        notificationRepository.findByDestinataireUsernameAndLueFalse(accesMetier.usernameCourant())
                .forEach(n -> n.setLue(true));
    }

    @Override
    public void lireMessages(Stage stage, String lien) {
        messagesNonLus(accesMetier.usernameCourant(), stage, lien).forEach(n -> n.setLue(true));
    }

    // ----- API REST

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> mesNotificationsDTO() {
        return mesNotifications().stream().map(this::toDTO).toList();
    }

    @Override
    public NotificationDTO lireDTO(Long id) {
        return toDTO(lire(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CompteursDTO compter() {
        String username = accesMetier.usernameCourant();
        CompteursDTO dto = new CompteursDTO();
        dto.setNotifications(notificationRepository.countByDestinataireUsernameAndLueFalse(username));
        dto.setMessages(accesMetier.estAdmin() ? messageRepository.compterNonLusPourAdministration()
                : messageRepository.compterNonLus(username)
                        + messageRepository.nonLusAdministration(accesMetier.personneCourante().getId(), false).size());
        return dto;
    }

    private NotificationDTO toDTO(Notification e) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(e.getId());
        dto.setType(e.getType());
        dto.setTexte(e.getTexte());
        dto.setLien(e.getLien());
        dto.setDate(e.getDate());
        dto.setLue(e.isLue());
        return dto;
    }
}
