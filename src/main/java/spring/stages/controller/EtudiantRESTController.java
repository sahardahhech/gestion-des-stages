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

import spring.stages.dto.EtudiantDTO;
import spring.stages.metier.IEtudiantMetier;

/**
 * API REST des étudiants.
 */
@RestController
@RequestMapping("/api/etudiants")
@Secured("ROLE_ADMIN")
public class EtudiantRESTController {

    @Autowired
    private IEtudiantMetier etudiantMetier;

    @GetMapping
    public List<EtudiantDTO> lister() {
        return etudiantMetier.listerDTO();
    }

    @GetMapping("/{id}")
    public EtudiantDTO consulter(@PathVariable("id") Long id) {
        return etudiantMetier.consulterDTO(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO creer(@Valid @RequestBody EtudiantDTO dto) {
        return etudiantMetier.creerDTO(dto);
    }

    @PutMapping("/{id}")
    public EtudiantDTO modifier(@PathVariable("id") Long id, @Valid @RequestBody EtudiantDTO dto) {
        return etudiantMetier.modifierDTO(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        etudiantMetier.supprimer(id);
    }
}
