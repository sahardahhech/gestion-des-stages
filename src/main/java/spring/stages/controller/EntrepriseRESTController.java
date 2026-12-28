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

import spring.stages.dto.EntrepriseDTO;
import spring.stages.metier.IEntrepriseMetier;

/**
 * API REST des entreprises.
 */
@RestController
@RequestMapping("/api/entreprises")
@Secured("ROLE_ADMIN")
public class EntrepriseRESTController {

    @Autowired
    private IEntrepriseMetier entrepriseMetier;

    @GetMapping
    public List<EntrepriseDTO> lister() {
        return entrepriseMetier.listerDTO();
    }

    @GetMapping("/{id}")
    public EntrepriseDTO consulter(@PathVariable("id") Long id) {
        return entrepriseMetier.consulterDTO(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO creer(@Valid @RequestBody EntrepriseDTO dto) {
        return entrepriseMetier.creerDTO(dto);
    }

    @PutMapping("/{id}")
    public EntrepriseDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody EntrepriseDTO dto) {
        return entrepriseMetier.modifierDTO(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        entrepriseMetier.supprimer(id);
    }
}
