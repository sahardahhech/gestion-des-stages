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

import spring.stages.dto.EnseignantDTO;
import spring.stages.metier.IEnseignantMetier;

/**
 * API REST des enseignants.
 */
@RestController
@RequestMapping("/api/enseignants")
@Secured("ROLE_ADMIN")
public class EnseignantRESTController {

    @Autowired
    private IEnseignantMetier enseignantMetier;

    @GetMapping
    public List<EnseignantDTO> lister() {
        return enseignantMetier.listerDTO();
    }

    @GetMapping("/{id}")
    public EnseignantDTO consulter(@PathVariable("id") Long id) {
        return enseignantMetier.consulterDTO(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO creer(@Valid @RequestBody EnseignantDTO dto) {
        return enseignantMetier.creerDTO(dto);
    }

    @PutMapping("/{id}")
    public EnseignantDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody EnseignantDTO dto) {
        return enseignantMetier.modifierDTO(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        enseignantMetier.supprimer(id);
    }
}
