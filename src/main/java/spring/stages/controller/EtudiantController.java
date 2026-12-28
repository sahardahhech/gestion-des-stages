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
import spring.stages.metier.IEtudiantMetier;
import spring.stages.metier.ISuiviMetier;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.User;

/**
 * Pages Thymeleaf de gestion des étudiants (administrateur).
 */
@Controller
@RequestMapping("/etudiants")
@Secured("ROLE_ADMIN")
public class EtudiantController {

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private ISuiviMetier suiviMetier;

    @Autowired
    private IEnseignantMetier enseignantMetier;

    // seuls ces champs du formulaire peuvent remplir l'entité
    @InitBinder("etudiant")
    public void champsAutorises(WebDataBinder binder) {
        binder.setAllowedFields("id", "nom", "prenom", "email", "numeroInscription",
                "filiere", "niveau", "encadrant.id", "user.username", "user.password",
                "user.actived");
    }

    @GetMapping("/index")
    public String index(Model model,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "critere", defaultValue = "") String critere,
            @RequestParam(name = "motCle", defaultValue = "") String mc) {
        Page<Etudiant> pg = etudiantMetier.rechercher(critere, mc, p);
        // numéros des pages pour la barre de navigation
        int[] pages = new int[pg.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        model.addAttribute("pages", pages);
        model.addAttribute("pageEtudiants", pg);
        model.addAttribute("pageCourante", pg.getNumber());
        model.addAttribute("critere", critere);
        model.addAttribute("motCle", mc);
        return "etudiants/index";
    }

    // consultation, ouverte par la liste et par la recherche
    @GetMapping("/fiche")
    public String fiche(Model model, @RequestParam("id") Long id) {
        Etudiant etudiant = etudiantMetier.consulter(id);
        model.addAttribute("etudiant", etudiant);
        Stage stage = etudiant.getStage();
        if (stage != null) {
            model.addAttribute("stage", stage);
            model.addAttribute("etapes", suiviMetier.etapes(stage.getId()));
            model.addAttribute("avancements", suiviMetier.avancements(stage.getId()));
        }
        return "etudiants/fiche";
    }

    @GetMapping("/form")
    public String form(Model model) {
        Etudiant etudiant = new Etudiant();
        etudiant.setUser(new User());
        return formulaire(model, etudiant);
    }

    @PostMapping("/save")
    public String save(Model model, @Valid @ModelAttribute("etudiant") Etudiant etudiant, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                etudiantMetier.creer(etudiant);
                redirect.addFlashAttribute("succes", "Étudiant enregistré");
                return "redirect:/etudiants/index";
            } catch (RegleMetierException e) {
                // règle métier non respectée : message affiché sous le champ concerné
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, etudiant);
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam("id") Long id) {
        return formulaire(model, etudiantMetier.consulter(id));
    }

    @PostMapping("/update")
    public String update(Model model, @Valid @ModelAttribute("etudiant") Etudiant etudiant, BindingResult bindingResult,
            RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                etudiantMetier.modifier(etudiant);
                redirect.addFlashAttribute("succes", "Étudiant modifié");
                return "redirect:/etudiants/index";
            } catch (RegleMetierException e) {
                bindingResult.rejectValue(e.getChamp(), "metier", e.getMessage());
            }
        }
        return formulaire(model, etudiant);
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int p,
            @RequestParam(name = "critere", defaultValue = "") String critere,
            @RequestParam(name = "motCle", defaultValue = "") String mc,
            RedirectAttributes redirect) {
        try {
            etudiantMetier.supprimer(id);
            redirect.addFlashAttribute("succes", "Étudiant supprimé");
        } catch (ConflitException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        redirect.addAttribute("page", p);
        redirect.addAttribute("critere", critere);
        redirect.addAttribute("motCle", mc);
        return "redirect:/etudiants/index";
    }

    private String formulaire(Model model, Etudiant etudiant) {
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("enseignants", enseignantMetier.lister());
        return "etudiants/form";
    }
}
