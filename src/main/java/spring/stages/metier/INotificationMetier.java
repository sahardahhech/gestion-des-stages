package spring.stages.metier;

import java.util.List;
import java.util.Map;

import spring.stages.dto.CompteursDTO;
import spring.stages.dto.NotificationDTO;
import spring.stages.model.Notification;
import spring.stages.model.Stage;
import spring.stages.model.TypeNotification;
import spring.stages.model.User;

/**
 * Notifications : création par les autres services, lecture par le destinataire.
 */
public interface INotificationMetier {

    // ----- création

    void notifierEtudiant(Stage stage, TypeNotification type, String texte);

    // ne fait rien si l'étudiant n'a pas d'encadrant
    void notifierEncadrant(Stage stage, TypeNotification type, String texte);

    void notifierAdministrateurs(Stage stage, TypeNotification type, String texte);

    // message d'une conversation : lien est l'adresse de la conversation
    void notifierMessage(User destinataire, Stage stage, String texte, String lien);

    // ----- information écrite par l'utilisateur connecté

    // choix possibles selon le rôle : valeur du formulaire et libellé affiché
    Map<String, String> destinataires();

    // retourne le nombre de personnes prévenues
    int envoyerInformation(String destinataire, String texte);

    // ----- utilisateur connecté

    // les 50 plus récentes
    List<Notification> mesNotifications();

    // marque la notification comme lue et la retourne
    Notification lire(Long id);

    void toutLire();

    // la conversation est ouverte : ses notifications n'ont plus d'intérêt
    void lireMessages(Stage stage, String lien);

    // ----- API REST

    List<NotificationDTO> mesNotificationsDTO();

    NotificationDTO lireDTO(Long id);

    CompteursDTO compter();
}
