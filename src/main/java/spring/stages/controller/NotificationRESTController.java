package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.CompteursDTO;
import spring.stages.dto.NotificationDTO;
import spring.stages.metier.INotificationMetier;

/**
 * API REST des notifications de l'utilisateur connecté.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationRESTController {

    @Autowired
    private INotificationMetier notificationMetier;

    @GetMapping
    public List<NotificationDTO> lister() {
        return notificationMetier.mesNotificationsDTO();
    }

    // notifications et messages non lus, demandés régulièrement par notifications.js
    @GetMapping("/nombre")
    public CompteursDTO compter() {
        return notificationMetier.compter();
    }

    @PutMapping("/{id}/lecture")
    public NotificationDTO lire(@PathVariable("id") Long id) {
        return notificationMetier.lireDTO(id);
    }

    @PutMapping("/lecture")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void toutLire() {
        notificationMetier.toutLire();
    }
}
