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
import spring.stages.metier.IEnseignantMetier;
import spring.stages.model.Enseignant;
import spring.stages.model.User;

/**
 * Pages Thymeleaf de gestion des enseignants (administrateur).
 */
@Controller
@RequestMapping("/enseignants")
@Secured("ROLE_ADMIN")
public class EnseignantController {

    @Autowired
    private IEnseignantMetier enseignantMetier;

    // seuls ces champs du formulaire peuvent remplir l'entité
    @InitBinder("enseignant")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("id", "nom", "prenom", "email", "specialite",
                "grade", "user.username", "user.password", "user.actived");
    }

    @GetMapping("/index")
    public String index(Model model,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "motCle", defaultValue = "") String mc) {
        Page<Enseignant> pg = enseignantMetier.rechercher(mc, p);
        // numéros des pages pour la barre de navigation
        int[] pages = new int[pg.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        model.addAttribute("pages", pages);
        model.addAttribute("pageEnseignants", pg);
        model.addAttribute("pageCourante", pg.getNumber());
        model.addAttribute("motCle", mc);
        return "enseignants/index";
    }

    // consultation, ouverte par la liste et par la recherche
    @GetMapping("/fiche")
    public String fiche(Model model, @RequestParam("id") Long id) {
        Enseignant enseignant = enseignantMetier.consulter(id);
        model.addAttribute("enseignant", enseignant);
        return "enseignants/fiche";
    }

    @GetMapping("/form")
    public String form(Model model) {
        Enseignant enseignant = new Enseignant();
        enseignant.setUser(new User());
        return formulaire(model, enseignant);
    }

    @PostMapping("/save")
    public String save(Model model, @Valid @ModelAttribute("enseignant") Enseignant enseignant, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                enseignantMetier.creer(enseignant);
                redirect.addFlashAttribute("succes", "Enseignant enregistré");
                return "redirect:/enseignants/index";
            } catch (RegleMetierException e) {
                // règle métier non respectée : message affiché sous le champ concerné
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, enseignant);
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam("id") Long id) {
        return formulaire(model, enseignantMetier.consulter(id));
    }

    @PostMapping("/update")
    public String update(Model model, @Valid @ModelAttribute("enseignant") Enseignant enseignant, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                enseignantMetier.modifier(enseignant);
                redirect.addFlashAttribute("succes", "Enseignant modifié");
                return "redirect:/enseignants/index";
            } catch (RegleMetierException e) {
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, enseignant);
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "motCle", defaultValue = "") String mc,
            RedirectAttributes redirect) {
        try {
            enseignantMetier.supprimer(id);
            redirect.addFlashAttribute("succes", "Enseignant supprimé");
        } catch (ConflitException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        redirect.addAttribute("page", p);
        redirect.addAttribute("motCle", mc);
        return "redirect:/enseignants/index";
    }

    private String formulaire(Model model, Enseignant enseignant) {
        model.addAttribute("enseignant", enseignant);
        return "enseignants/form";
    }
}
