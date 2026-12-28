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
import spring.stages.model.Entreprise;

/**
 * Pages Thymeleaf de gestion des entreprises (administrateur).
 */
@Controller
@RequestMapping("/entreprises")
@Secured("ROLE_ADMIN")
public class EntrepriseController {

    @Autowired
    private IEntrepriseMetier entrepriseMetier;

    // seuls ces champs du formulaire peuvent remplir l'entité
    @InitBinder("entreprise")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("id", "raisonSociale", "secteur", "adresse", "email",
                "telephone");
    }

    @GetMapping("/index")
    public String index(Model model,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "motCle", defaultValue = "") String mc) {
        Page<Entreprise> pg = entrepriseMetier.rechercher(mc, p);
        // numéros des pages pour la barre de navigation
        int[] pages = new int[pg.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        model.addAttribute("pages", pages);
        model.addAttribute("pageEntreprises", pg);
        model.addAttribute("pageCourante", pg.getNumber());
        model.addAttribute("motCle", mc);
        return "entreprises/index";
    }

    // consultation, ouverte par la liste et par la recherche
    @GetMapping("/fiche")
    public String fiche(Model model, @RequestParam("id") Long id) {
        Entreprise entreprise = entrepriseMetier.consulter(id);
        model.addAttribute("entreprise", entreprise);
        return "entreprises/fiche";
    }

    @GetMapping("/form")
    public String form(Model model) {
        Entreprise entreprise = new Entreprise();
        return formulaire(model, entreprise);
    }

    @PostMapping("/save")
    public String save(Model model, @Valid @ModelAttribute("entreprise") Entreprise entreprise, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                entrepriseMetier.creer(entreprise);
                redirect.addFlashAttribute("succes", "Entreprise enregistrée");
                return "redirect:/entreprises/index";
            } catch (RegleMetierException e) {
                // règle métier non respectée : message affiché sous le champ concerné
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, entreprise);
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam("id") Long id) {
        return formulaire(model, entrepriseMetier.consulter(id));
    }

    @PostMapping("/update")
    public String update(Model model, @Valid @ModelAttribute("entreprise") Entreprise entreprise, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                entrepriseMetier.modifier(entreprise);
                redirect.addFlashAttribute("succes", "Entreprise modifiée");
                return "redirect:/entreprises/index";
            } catch (RegleMetierException e) {
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, entreprise);
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "motCle", defaultValue = "") String mc,
            RedirectAttributes redirect) {
        try {
            entrepriseMetier.supprimer(id);
            redirect.addFlashAttribute("succes", "Entreprise supprimée");
        } catch (ConflitException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        redirect.addAttribute("page", p);
        redirect.addAttribute("motCle", mc);
        return "redirect:/entreprises/index";
    }

    private String formulaire(Model model, Entreprise entreprise) {
        model.addAttribute("entreprise", entreprise);
        return "entreprises/form";
    }
}
