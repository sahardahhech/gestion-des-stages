package spring.stages.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import spring.stages.dto.ConversationDTO;
import spring.stages.dto.MessageDTO;
import spring.stages.metier.IMessagerieMetier;

/**
 * API REST de la messagerie. {cle} vaut « stage-3 » ou « personne-12 » ; le métier vérifie l'accès.
 */
@RestController
@RequestMapping("/api/messages")
@Secured({ "ROLE_ADMIN", "ROLE_ENSEIGNANT", "ROLE_ETUDIANT" })
public class MessagerieRESTController {

    @Autowired
    private IMessagerieMetier messagerieMetier;

    @GetMapping
    public List<ConversationDTO> conversations() {
        return messagerieMetier.conversations();
    }

    @GetMapping("/{cle}")
    public List<MessageDTO> messages(@PathVariable("cle") String cle) {
        return messagerieMetier.messages(cle);
    }

    @PostMapping("/{cle}")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDTO envoyer(@PathVariable("cle") String cle, @Valid @RequestBody MessageDTO dto) {
        return messagerieMetier.envoyer(cle, dto.getContenu());
    }

    @PutMapping("/{cle}/lecture")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void lire(@PathVariable("cle") String cle) {
        messagerieMetier.lire(cle);
    }
}
