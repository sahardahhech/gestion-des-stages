package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

import spring.stages.exception.ConflitException;
import spring.stages.exception.RegleMetierException;
import spring.stages.metier.IEntrepriseMetier;
import spring.stages.metier.IEtudiantMetier;
import spring.stages.metier.IStageMetier;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;

/**
 * Pages Thymeleaf de gestion des stages (administrateur).
 */
@Controller
@RequestMapping("/stages")
@Secured("ROLE_ADMIN")
public class StageController {

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private IEntrepriseMetier entrepriseMetier;

    // seuls ces champs du formulaire peuvent remplir l'entité
    @InitBinder("stage")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("id", "sujet", "description", "dateDebut", "dateFin",
                "statut", "etudiant.id", "entreprise.id");
    }

    @GetMapping("/index")
    public String index(Model model,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "critere", defaultValue = "") String critere,
            @RequestParam(name = "motCle", defaultValue = "") String mc) {
        Page<Stage> pg = stageMetier.rechercher(critere, mc, p);
        // numéros des pages pour la barre de navigation
        int[] pages = new int[pg.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        model.addAttribute("pages", pages);
        model.addAttribute("pageStages", pg);
        model.addAttribute("pageCourante", pg.getNumber());
        model.addAttribute("critere", critere);
        model.addAttribute("motCle", mc);
        return "stages/index";
    }

    @GetMapping("/form")
    public String form(Model model) {
        Stage stage = new Stage();
        return formulaire(model, stage);
    }

    @PostMapping("/save")
    public String save(Model model, @Valid @ModelAttribute("stage") Stage stage, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                stageMetier.creer(stage);
                redirect.addFlashAttribute("succes", "Stage enregistré");
                return "redirect:/stages/index";
            } catch (RegleMetierException e) {
                // règle métier non respectée : message affiché sous le champ concerné
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, stage);
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam("id") Long id) {
        return formulaire(model, stageMetier.consulter(id));
    }

    @PostMapping("/update")
    public String update(Model model, @Valid @ModelAttribute("stage") Stage stage, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                stageMetier.modifier(stage);
                redirect.addFlashAttribute("succes", "Stage modifié");
                return "redirect:/stages/index";
            } catch (RegleMetierException e) {
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, stage);
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "critere", defaultValue = "") String critere,
            @RequestParam(name = "motCle", defaultValue = "") String mc,
            RedirectAttributes redirect) {
        try {
            stageMetier.supprimer(id);
            redirect.addFlashAttribute("succes", "Stage supprimé");
        } catch (ConflitException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        redirect.addAttribute("page", p);
        redirect.addAttribute("critere", critere);
        redirect.addAttribute("motCle", mc);
        return "redirect:/stages/index";
    }

    private String formulaire(Model model, Stage stage) {
        model.addAttribute("stage", stage);
        model.addAttribute("etudiants", etudiantMetier.listerSansStage());
        model.addAttribute("entreprises", entrepriseMetier.lister());
        model.addAttribute("statuts", StatutStage.values());
        if (stage.getId() != null) {
            // en modification, l'étudiant est affiché sans pouvoir être changé
            model.addAttribute("etudiantNom",
                    stageMetier.consulter(stage.getId()).getEtudiant().getNomComplet());
        }
        return "stages/form";
    }
}
