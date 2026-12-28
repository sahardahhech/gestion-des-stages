package spring.stages.controller;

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
import spring.stages.model.Livrable;

/**
 * Livrables déposés par l'étudiant.
 */
@Controller
@RequestMapping("/livrables")
@Secured("ROLE_ETUDIANT")
public class LivrableController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @InitBinder("livrable")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("titre", "description", "lien");
    }

    @GetMapping("/form")
    public String form(Model model) {
        Livrable livrable = new Livrable();
        model.addAttribute("livrable", livrable);
        return "suivi/form-livrable";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("livrable") Livrable livrable, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "suivi/form-livrable";
        }
        suiviMetier.deposerLivrable(livrable);
        redirect.addFlashAttribute("succes", "Livrable déposé");
        return "redirect:/suivi/mon-stage";
    }
}
