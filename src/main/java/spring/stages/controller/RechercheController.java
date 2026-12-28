package spring.stages.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import spring.stages.dto.ResultatDTO;
import spring.stages.metier.IRechercheMetier;

/**
 * Page des résultats, ouverte avec la touche Entrée dans la barre de recherche.
 */
@Controller
public class RechercheController {

    @Autowired
    private IRechercheMetier rechercheMetier;

    @GetMapping("/recherche")
    public String rechercher(Model model, @RequestParam(name = "motCle", defaultValue = "") String motCle) {
        List<ResultatDTO> resultats = rechercheMetier.rechercher(motCle);
        // un nom complet, ou un seul résultat : on ouvre directement la page
        Optional<ResultatDTO> page = rechercheMetier.choisir(motCle, resultats);
        if (page.isPresent()) {
            return "redirect:" + page.get().getLien();
        }
        model.addAttribute("motCle", motCle);
        model.addAttribute("resultats", resultats);
        return "recherche";
    }
}
