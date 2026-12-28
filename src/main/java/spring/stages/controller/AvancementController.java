package spring.stages.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import spring.stages.metier.ISuiviMetier;
import spring.stages.model.Avancement;

/**
 * Avancements déclarés par l'étudiant.
 */
@Controller
@RequestMapping("/avancements")
@Secured("ROLE_ETUDIANT")
public class AvancementController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @InitBinder("avancement")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("date", "description", "pourcentage");
    }

    @GetMapping("/form")
    public String form(Model model) {
        Avancement avancement = new Avancement();
        avancement.setDate(LocalDate.now());
        model.addAttribute("avancement", avancement);
        return "suivi/form-avancement";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("avancement") Avancement avancement, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "suivi/form-avancement";
        }
        suiviMetier.ajouterAvancement(avancement);
        redirect.addFlashAttribute("succes", "Avancement enregistré");
        return "redirect:/suivi/mon-stage";
    }
}
