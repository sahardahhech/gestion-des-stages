package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import spring.stages.metier.IStatistiqueMetier;

/**
 * Page des statistiques (administrateur).
 */
@Controller
@RequestMapping("/statistiques")
@Secured("ROLE_ADMIN")
public class StatistiqueController {

    @Autowired
    private IStatistiqueMetier statistiqueMetier;

    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("parStatut", statistiqueMetier.parStatut());
        model.addAttribute("parEntreprise", statistiqueMetier.parEntreprise());
        model.addAttribute("parEnseignant", statistiqueMetier.parEnseignant());
        return "statistiques/index";
    }
}
