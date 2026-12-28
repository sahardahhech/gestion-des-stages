package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import spring.stages.dto.AvancementDTO;
import spring.stages.dto.LivrableDTO;
import spring.stages.dto.StageDTO;
import spring.stages.metier.IStageMetier;
import spring.stages.metier.ISuiviMetier;

/**
 * API REST de l'étudiant connecté, utilisée par l'interface CSR.
 */
@RestController
@RequestMapping("/api/mon-stage")
@Secured("ROLE_ETUDIANT")
public class MonStageRESTController {

    @Autowired
    private IStageMetier stageMetier;

    @Autowired
    private ISuiviMetier suiviMetier;

    @GetMapping
    public StageDTO monStage() {
        return stageMetier.monStageDTO();
    }

    @PostMapping("/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementDTO ajouterAvancement(@Valid @RequestBody AvancementDTO dto) {
        return suiviMetier.ajouterAvancementDTO(dto);
    }

    @PostMapping("/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO deposerLivrable(@Valid @RequestBody LivrableDTO dto) {
        return suiviMetier.deposerLivrableDTO(dto);
    }
}
