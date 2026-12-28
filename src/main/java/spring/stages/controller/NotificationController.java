package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import spring.stages.exception.DonneeInvalideException;
import spring.stages.metier.INotificationMetier;

/**
 * Page des notifications, pour les trois rôles. Chacun ne voit que les siennes.
 */
@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private INotificationMetier notificationMetier;

    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("notifications", notificationMetier.mesNotifications());
        return "notifications/index";
    }

    @GetMapping("/form")
    public String form(Model model, @RequestParam(name = "destinataire", defaultValue = "") String destinataire) {
        model.addAttribute("destinataire", destinataire);
        model.addAttribute("destinataires", notificationMetier.destinataires());
        return "notifications/form";
    }

    @PostMapping("/envoyer")
    public String envoyer(Model model, @RequestParam("destinataire") String destinataire,
            @RequestParam("texte") String texte, RedirectAttributes redirect) {
        try {
            int nombre = notificationMetier.envoyerInformation(destinataire, texte);
            redirect.addFlashAttribute("succes", "Notification envoyée à " + nombre + " personne(s)");
            return "redirect:/notifications/index";
        } catch (DonneeInvalideException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("texte", texte);
            return form(model, destinataire);
        }
    }

    // marque comme lue, puis ouvre la page concernée
    @PostMapping("/ouvrir")
    public String ouvrir(@RequestParam("id") Long id) {
        return "redirect:" + notificationMetier.lire(id).getLien();
    }

    @PostMapping("/tout-lire")
    public String toutLire() {
        notificationMetier.toutLire();
        return "redirect:/notifications/index";
    }
}
