package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import spring.stages.dto.ConversationDTO;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.metier.IMessagerieMetier;

/**
 * Page de la messagerie. Elle fonctionne sans JavaScript ; messagerie.js la rend instantanée.
 */
@Controller
@RequestMapping("/messages")
@Secured({ "ROLE_ADMIN", "ROLE_ENSEIGNANT", "ROLE_ETUDIANT" })
public class MessagerieController {

    @Autowired
    private IMessagerieMetier messagerieMetier;

    @GetMapping("/index")
    public String index(Model model, @RequestParam(name = "conversation", defaultValue = "") String cle) {
        List<ConversationDTO> conversations = messagerieMetier.conversations();
        // sans choix : la conversation la plus récente
        String choix = cle.isEmpty() && !conversations.isEmpty() ? conversations.get(0).getCle() : cle;
        if (!choix.isEmpty()) {
            messagerieMetier.lire(choix);
            model.addAttribute("messages", messagerieMetier.messages(choix));
            model.addAttribute("conversation", messagerieMetier.conversation(choix));
        }
        model.addAttribute("conversations", conversations);
        model.addAttribute("correspondants", messagerieMetier.correspondants());
        return "messages/index";
    }

    @PostMapping("/envoyer")
    public String envoyer(@RequestParam("conversation") String cle, @RequestParam("contenu") String contenu,
            RedirectAttributes redirect) {
        try {
            messagerieMetier.envoyer(cle, contenu);
        } catch (DonneeInvalideException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        redirect.addAttribute("conversation", cle);
        return "redirect:/messages/index";
    }
}
