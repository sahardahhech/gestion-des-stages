package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Notification;
import spring.stages.model.TypeNotification;

/**
 * Accès aux notifications d'un utilisateur.
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findTop50ByDestinataireUsernameOrderByDateDescIdDesc(String username);

    List<Notification> findByDestinataireUsernameAndLueFalse(String username);

    List<Notification> findByDestinataireUsernameAndStageIdAndTypeAndLueFalse(String username, Long stageId,
            TypeNotification type);

    List<Notification> findByDestinataireUsernameAndLienAndTypeAndLueFalse(String username, String lien,
            TypeNotification type);

    long countByDestinataireUsernameAndLueFalse(String username);

    void deleteByDestinataireUsername(String username);
}
