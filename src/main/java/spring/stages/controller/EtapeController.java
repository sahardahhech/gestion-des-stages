package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import spring.stages.metier.ISuiviMetier;
import spring.stages.model.Etape;

/**
 * Validation des étapes par l'encadrant.
 */
@Controller
@RequestMapping("/etapes")
@Secured("ROLE_ENSEIGNANT")
public class EtapeController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @PostMapping("/valider")
    public String valider(@RequestParam("id") Long id, RedirectAttributes redirect) {
        Etape etape = suiviMetier.validerEtape(id);
        redirect.addFlashAttribute("succes", "Étape validée");
        redirect.addAttribute("id", etape.getStage().getId());
        return "redirect:/suivi/stage";
    }
}
