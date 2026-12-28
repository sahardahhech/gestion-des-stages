package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.CompteDTO;
import spring.stages.metier.IAccesMetier;

/**
 * Donne aux pages CSR le nom de la personne connectée.
 */
@RestController
@RequestMapping("/api/compte")
public class CompteRESTController {

    @Autowired
    private IAccesMetier accesMetier;

    @GetMapping
    public CompteDTO compte() {
        return new CompteDTO(accesMetier.nomCourant());
    }
}
