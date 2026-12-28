package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.ResultatDTO;
import spring.stages.metier.IRechercheMetier;

/**
 * Résultats affichés sous la barre de recherche pendant la saisie (recherche.js).
 */
@RestController
@RequestMapping("/api/recherche")
public class RechercheRESTController {

    @Autowired
    private IRechercheMetier rechercheMetier;

    @GetMapping
    public List<ResultatDTO> rechercher(@RequestParam(name = "motCle", defaultValue = "") String motCle) {
        return rechercheMetier.rechercher(motCle);
    }
}
