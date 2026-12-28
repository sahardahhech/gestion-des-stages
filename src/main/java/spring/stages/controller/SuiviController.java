package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import spring.stages.metier.IEtudiantMetier;
import spring.stages.metier.IStageMetier;
import spring.stages.metier.ISuiviMetier;
import spring.stages.model.Stage;

/**
 * Suivi des stages : étudiants de l'encadrant, stage de l'étudiant, détail d'un stage.
 */
@Controller
@RequestMapping("/suivi")
public class SuiviController {

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private ISuiviMetier suiviMetier;

    // étudiants affectés à l'enseignant connecté
    @GetMapping("/mes-etudiants")
    @Secured("ROLE_ENSEIGNANT")
    public String mesEtudiants(Model model) {
        model.addAttribute("etudiants", etudiantMetier.mesEtudiants());
        return "suivi/mes-etudiants";
    }

    // stage de l'étudiant connecté
    @GetMapping("/mon-stage")
    @Secured("ROLE_ETUDIANT")
    public String monStage(Model model) {
        return detail(model, stageMetier.monStage());
    }

    // détail d'un stage : les droits sont vérifiés dans la couche métier
    @GetMapping("/stage")
    @Secured({ "ROLE_ADMIN", "ROLE_ENSEIGNANT", "ROLE_ETUDIANT" })
    public String stage(Model model, @RequestParam("id") Long id) {
        return detail(model, stageMetier.consulterAvecControle(id));
    }

    private String detail(Model model, Stage stage) {
        model.addAttribute("stage", stage);
        if (stage != null) {
            Long id = stage.getId();
            model.addAttribute("etapes", suiviMetier.etapes(id));
            model.addAttribute("reunions", suiviMetier.reunions(id));
            model.addAttribute("observations", suiviMetier.observations(id));
            model.addAttribute("avancements", suiviMetier.avancements(id));
            model.addAttribute("livrables", suiviMetier.livrables(id));
        }
        return "suivi/stage";
    }
}
