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

import spring.stages.dto.AvancementDTO;
import spring.stages.dto.EtapeDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.ObservationDTO;
import spring.stages.dto.ReunionDTO;
import spring.stages.dto.StageDTO;
import spring.stages.metier.IStageMetier;
import spring.stages.metier.ISuiviMetier;

/**
 * API REST des stages.
 */
@RestController
@RequestMapping("/api/stages")
public class StageRESTController {

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private ISuiviMetier suiviMetier;

    @GetMapping
    @Secured("ROLE_ADMIN")
    public List<StageDTO> lister() {
        return stageMetier.listerDTO();
    }

    // administrateur, encadrant ou étudiant concerné (vérifié dans le métier)
    @GetMapping("/{id}")
    public StageDTO consulter(@PathVariable("id") Long id) {
        return stageMetier.consulterAvecControleDTO(id);
    }

    @PostMapping
    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO creer(@Valid @RequestBody StageDTO dto) {
        return stageMetier.creerDTO(dto);
    }

    @PutMapping("/{id}")
    @Secured("ROLE_ADMIN")
    public StageDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody StageDTO dto) {
        return stageMetier.modifierDTO(id, dto);
    }

    @DeleteMapping("/{id}")
    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        stageMetier.supprimer(id);
    }

    // ----- éléments de suivi d'un stage

    @GetMapping("/{id}/etapes")
    public List<EtapeDTO> etapes(@PathVariable("id") Long id) {
        return suiviMetier.etapesDTO(id);
    }

    @GetMapping("/{id}/reunions")
    public List<ReunionDTO> reunions(@PathVariable("id") Long id) {
        return suiviMetier.reunionsDTO(id);
    }

    @GetMapping("/{id}/observations")
    public List<ObservationDTO> observations(@PathVariable("id") Long id) {
        return suiviMetier.observationsDTO(id);
    }

    @GetMapping("/{id}/avancements")
    public List<AvancementDTO> avancements(@PathVariable("id") Long id) {
        return suiviMetier.avancementsDTO(id);
    }

    @GetMapping("/{id}/livrables")
    public List<LivrableDTO> livrables(@PathVariable("id") Long id) {
        return suiviMetier.livrablesDTO(id);
    }
}
