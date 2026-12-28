package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import spring.stages.dto.EtapeDTO;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.dto.StageDTO;
import spring.stages.metier.IEtudiantMetier;
import spring.stages.metier.IStageMetier;
import spring.stages.metier.ISuiviMetier;

/**
 * API REST de l'encadrant : ses étudiants, leurs stages, étapes, réunions et observations.
 */
@RestController
@RequestMapping("/api")
@Secured("ROLE_ENSEIGNANT")
public class SuiviRESTController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @Autowired
    private IStageMetier stageMetier;

    // étudiants et stages de l'enseignant connecté, lus par l'espace React
    @GetMapping("/mes-etudiants")
    public List<EtudiantDTO> mesEtudiants() {
        return etudiantMetier.mesEtudiantsDTO();
    }

    @GetMapping("/mes-stages")
    public List<StageDTO> mesStages() {
        return stageMetier.mesStagesDTO();
    }

    @PutMapping("/etapes/{id}/validation")
    public EtapeDTO validerEtape(@PathVariable("id") Long id) {
        return suiviMetier.validerEtapeDTO(id);
    }

    @PostMapping("/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDTO creerReunion(@Valid @RequestBody ReunionDTO dto) {
        return suiviMetier.creerReunionDTO(dto);
    }

    @PutMapping("/reunions/{id}")
    public ReunionDTO modifierReunion(@PathVariable("id") Long id, @Valid @RequestBody ReunionDTO dto) {
        return suiviMetier.modifierReunionDTO(id, dto);
    }

    @DeleteMapping("/reunions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable("id") Long id) {
        suiviMetier.supprimerReunion(id);
    }

    @PostMapping("/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDTO ajouterObservation(@Valid @RequestBody ObservationDTO dto) {
        return suiviMetier.ajouterObservationDTO(dto);
    }
}
