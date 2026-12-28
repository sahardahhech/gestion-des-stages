package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.EvenementDTO;
import spring.stages.metier.ISuiviMetier;

/**
 * Dates importantes des stages, lues par le calendrier (bureau.js). Le métier limite les stages selon le rôle.
 */
@RestController
@RequestMapping("/api/evenements")
public class CalendrierRESTController {

    @Autowired
    private ISuiviMetier suiviMetier;

    @GetMapping
    public List<EvenementDTO> evenements(@RequestParam(name = "stageId", required = false) Long stageId) {
        return suiviMetier.evenements(stageId);
    }
}
