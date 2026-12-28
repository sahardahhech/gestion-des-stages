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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import spring.stages.metier.IStageMetier;
import spring.stages.metier.ISuiviMetier;
import spring.stages.model.Observation;
import spring.stages.model.TypeObservation;

/**
 * Observations et recommandations de l'encadrant.
 */
@Controller
@RequestMapping("/observations")
@Secured("ROLE_ENSEIGNANT")
public class ObservationController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @Autowired
    private IStageMetier stageMetier;

    @InitBinder("observation")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("type", "contenu");
    }

    @GetMapping("/form")
    public String form(Model model, @RequestParam("stageId") Long stageId) {
        return formulaire(model, new Observation(), stageId);
    }

    @PostMapping("/save")
    public String save(Model model, @RequestParam("stageId") Long stageId,
            @Valid @ModelAttribute("observation") Observation observation, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return formulaire(model, observation, stageId);
        }
        suiviMetier.ajouterObservation(stageId, observation);
        redirect.addFlashAttribute("succes", "Remarque enregistrée");
        redirect.addAttribute("id", stageId);
        return "redirect:/suivi/stage";
    }

    private String formulaire(Model model, Observation observation, Long stageId) {
        model.addAttribute("observation", observation);
        model.addAttribute("types", TypeObservation.values());
        model.addAttribute("stage", stageMetier.consulterAvecControle(stageId));
        return "suivi/form-observation";
    }
}
