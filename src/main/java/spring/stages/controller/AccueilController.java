package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import spring.stages.metier.IEtudiantMetier;
import spring.stages.metier.IStageMetier;
import spring.stages.metier.IStatistiqueMetier;
import spring.stages.metier.ISuiviMetier;
import spring.stages.model.Stage;

/**
 * Tableau de bord : chaque rôle a sa propre vue et ses propres données.
 */
@Controller
public class AccueilController {

    @Autowired
    private IStatistiqueMetier statistiqueMetier;

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private ISuiviMetier suiviMetier;

    @GetMapping("/accueil")
    public String accueil(Model model, HttpServletRequest request) {
        if (request.isUserInRole("ADMIN")) {
            return accueilAdmin(model);
        }
        if (request.isUserInRole("ENSEIGNANT")) {
            model.addAttribute("etudiants", etudiantMetier.mesEtudiants());
            model.addAttribute("reunions", suiviMetier.prochainesReunionsEncadrant());
            return "accueil/enseignant";
        }
        return accueilEtudiant(model);
    }

    private String accueilAdmin(Model model) {
        model.addAttribute("stages", stageMetier.listerEnCours());
        model.addAttribute("nbEtudiants", statistiqueMetier.nombreEtudiants());
        model.addAttribute("nbEnseignants", statistiqueMetier.nombreEnseignants());
        model.addAttribute("nbEntreprises", statistiqueMetier.nombreEntreprises());
        model.addAttribute("nbStages", statistiqueMetier.nombreStages());
        model.addAttribute("sansStage", statistiqueMetier.nombreSansStage());
        model.addAttribute("sansEncadrant", statistiqueMetier.nombreSansEncadrant());
        model.addAttribute("parStatut", statistiqueMetier.parStatut());
        return "accueil/admin";
    }

    private String accueilEtudiant(Model model) {
        Stage stage = stageMetier.monStage();
        model.addAttribute("stage", stage);
        if (stage != null) {
            model.addAttribute("etapes", suiviMetier.etapes(stage.getId()));
            model.addAttribute("avancements", suiviMetier.avancements(stage.getId()));
            model.addAttribute("observations", suiviMetier.observations(stage.getId()));
            model.addAttribute("reunions", suiviMetier.prochainesReunionsEtudiant());
        }
        return "accueil/etudiant";
    }
}
