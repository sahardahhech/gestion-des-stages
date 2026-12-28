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
import spring.stages.model.Reunion;

/**
 * Réunions de suivi gérées par l'encadrant.
 */
@Controller
@RequestMapping("/reunions")
@Secured("ROLE_ENSEIGNANT")
public class ReunionController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @Autowired
    private IStageMetier stageMetier;

    @InitBinder("reunion")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("id", "date", "lieu", "ordreDuJour", "compteRendu");
    }

    @GetMapping("/form")
    public String form(Model model, @RequestParam("stageId") Long stageId) {
        return formulaire(model, new Reunion(), stageId);
    }

    @PostMapping("/save")
    public String save(Model model, @RequestParam("stageId") Long stageId,
            @Valid @ModelAttribute("reunion") Reunion reunion, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return formulaire(model, reunion, stageId);
        }
        suiviMetier.creerReunion(stageId, reunion);
        return retourStage(redirect, stageId, "Réunion enregistrée");
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam("id") Long id) {
        Reunion reunion = suiviMetier.consulterReunion(id);
        return formulaire(model, reunion, reunion.getStage().getId());
    }

    @PostMapping("/update")
    public String update(Model model, @RequestParam("stageId") Long stageId,
            @Valid @ModelAttribute("reunion") Reunion reunion, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return formulaire(model, reunion, stageId);
        }
        Reunion modifiee = suiviMetier.modifierReunion(reunion);
        return retourStage(redirect, modifiee.getStage().getId(), "Réunion modifiée");
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") Long id, RedirectAttributes redirect) {
        return retourStage(redirect, suiviMetier.supprimerReunion(id), "Réunion supprimée");
    }

    private String formulaire(Model model, Reunion reunion, Long stageId) {
        model.addAttribute("reunion", reunion);
        // vérifie aussi que l'enseignant a accès à ce stage
        model.addAttribute("stage", stageMetier.consulterAvecControle(stageId));
        return "suivi/form-reunion";
    }

    private String retourStage(RedirectAttributes redirect, Long stageId, String message) {
        redirect.addFlashAttribute("succes", message);
        redirect.addAttribute("id", stageId);
        return "redirect:/suivi/stage";
    }
}
