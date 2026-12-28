package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.StatDTO;
import spring.stages.dto.StatDetailDTO;
import spring.stages.metier.IStatistiqueMetier;

/**
 * API REST des statistiques (administrateur).
 */
@RestController
@RequestMapping("/api/statistiques")
@Secured("ROLE_ADMIN")
public class StatistiqueRESTController {

    @Autowired
    private IStatistiqueMetier statistiqueMetier;

    @GetMapping("/statut")
    public List<StatDTO> parStatut() {
        return statistiqueMetier.parStatut();
    }

    @GetMapping("/entreprise")
    public List<StatDetailDTO> parEntreprise() {
        return statistiqueMetier.parEntreprise();
    }

    @GetMapping("/enseignant")
    public List<StatDetailDTO> parEnseignant() {
        return statistiqueMetier.parEnseignant();
    }
}
