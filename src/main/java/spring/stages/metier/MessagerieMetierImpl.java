package spring.stages.metier;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.ConversationDTO;
import spring.stages.dto.MessageDTO;
import spring.stages.exception.DonneeInvalideException;
import spring.stages.exception.RessourceIntrouvableException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Message;
import spring.stages.model.Personne;
import spring.stages.model.Stage;
import spring.stages.model.User;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.MessageRepository;
import spring.stages.repository.PersonneRepository;
import spring.stages.repository.StageRepository;
import spring.stages.repository.UserRepository;

@Service
@Transactional
public class MessagerieMetierImpl implements IMessagerieMetier {

    private static final int TAILLE_MAX = 1000;
    private static final String CLE_STAGE = "stage-";
    private static final String CLE_PERSONNE = "personne-";
    private static final String ADMINISTRATION = "Administration";

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private PersonneRepository personneRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IAccesMetier accesMetier;

    @Autowired
    private INotificationMetier notificationMetier;

    @Override
    @Transactional(readOnly = true)
    public List<ConversationDTO> conversations() {
        List<ConversationDTO> liste = new ArrayList<>();
        if (accesMetier.estAdmin()) {
            messageRepository.findPersonnesEnConversation().forEach(p -> liste.add(toDTO(p)));
        } else {
            Personne personne = accesMetier.personneCourante();
            List<Etudiant> etudiants = personne instanceof Etudiant etudiant ? List.of(etudiant)
                    : etudiantRepository.findByEncadrantIdOrderByNom(personne.getId());
            etudiants.stream().map(Etudiant::getStage).filter(stage -> stage != null)
                    .forEach(stage -> liste.add(toDTO(stage)));
            liste.add(toDTO(personne));
        }
        // les conversations sans message sont à la fin
        liste.sort(Comparator.comparing(ConversationDTO::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
        return liste;
    }

    @Override
    @Transactional(readOnly = true)
    public ConversationDTO conversation(String cle) {
        Conversation conversation = trouver(cle);
        return conversation.stage() != null ? toDTO(conversation.stage()) : toDTO(conversation.personne());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Personne> correspondants() {
        return accesMetier.estAdmin() ? personneRepository.findAll(Sort.by("nom", "prenom")) : List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> messages(String cle) {
        Conversation conversation = trouver(cle);
        List<Message> messages = conversation.stage() != null
                ? messageRepository.findByStageIdOrderByDateAscIdAsc(conversation.stage().getId())
                : messageRepository.findByPersonneIdOrderByDateAscIdAsc(conversation.personne().getId());
        return messages.stream().map(this::toDTO).toList();
    }

    @Override
    public void lire(String cle) {
        Conversation conversation = trouver(cle);
        List<Message> recus = conversation.stage() != null
                ? messageRepository.findByStageIdAndLuFalseAndAuteurUsernameNot(conversation.stage().getId(),
                        accesMetier.usernameCourant())
                : messageRepository.nonLusAdministration(conversation.personne().getId(), accesMetier.estAdmin());
        recus.forEach(m -> m.setLu(true));
        notificationMetier.lireMessages(conversation.stage(), lien(cle));
    }

    @Override
    public MessageDTO envoyer(String cle, String contenu) {
        Conversation conversation = trouver(cle);
        if (contenu == null || contenu.isBlank()) {
            throw new DonneeInvalideException("contenu", "Le message est vide");
        }
        if (contenu.length() > TAILLE_MAX) {
            throw new DonneeInvalideException("contenu", "1000 caractères au maximum");
        }
        return toDTO(conversation.stage() != null ? envoyer(conversation.stage(), contenu.trim())
                : envoyer(conversation.personne(), contenu.trim()));
    }

    // entre l'étudiant et son encadrant
    private Message envoyer(Stage stage, String contenu) {
        Etudiant etudiant = stage.getEtudiant();
        Enseignant encadrant = etudiant.getEncadrant();
        if (encadrant == null) {
            throw new DonneeInvalideException("contenu", "Vous n'avez pas encore d'encadrant");
        }
        boolean parEtudiant = etudiant.getUser().getUsername().equals(accesMetier.usernameCourant());
        Personne auteur = parEtudiant ? etudiant : encadrant;
        Personne lecteur = parEtudiant ? encadrant : etudiant;
        notificationMetier.notifierMessage(lecteur.getUser(), stage, "Nouveau message de " + auteur.getNomComplet(),
                lien(CLE_STAGE + stage.getId()));
        return messageRepository.save(new Message(contenu, LocalDateTime.now(), auteur.getUser(), stage));
    }

    // entre la personne et l'administration
    private Message envoyer(Personne personne, String contenu) {
        String lien = lien(CLE_PERSONNE + personne.getId());
        User auteur = userRepository.findById(accesMetier.usernameCourant())
                .orElseThrow(() -> new RessourceIntrouvableException("Compte introuvable"));
        if (accesMetier.estAdmin()) {
            notificationMetier.notifierMessage(personne.getUser(), null, "Nouveau message de l'administration", lien);
        } else {
            userRepository.findByRolesRole("ADMIN").forEach(admin -> notificationMetier.notifierMessage(admin, null,
                    "Nouveau message de " + personne.getNomComplet(), lien));
        }
        return messageRepository.save(new Message(contenu, LocalDateTime.now(), auteur, personne));
    }

    private String lien(String cle) {
        return "/messages/index?conversation=" + cle;
    }

    // un seul des deux est rempli
    private record Conversation(Stage stage, Personne personne) {
    }

    // l'accès est vérifié ici, donc pour toutes les actions de la messagerie
    private Conversation trouver(String cle) {
        if (cle.matches(CLE_STAGE + "\\d{1,18}")) {
            Stage stage = stageRepository.findById(Long.valueOf(cle.substring(CLE_STAGE.length())))
                    .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable"));
            accesMetier.verifierConversation(stage);
            return new Conversation(stage, null);
        }
        if (cle.matches(CLE_PERSONNE + "\\d{1,18}")) {
            Personne personne = personneRepository.findById(Long.valueOf(cle.substring(CLE_PERSONNE.length())))
                    .orElseThrow(() -> new RessourceIntrouvableException("Personne introuvable"));
            accesMetier.verifierConversation(personne);
            return new Conversation(null, personne);
        }
        throw new RessourceIntrouvableException("Conversation introuvable");
    }

    // ----- conversions entité / DTO

    private ConversationDTO toDTO(Stage stage) {
        String username = accesMetier.usernameCourant();
        Etudiant etudiant = stage.getEtudiant();
        Enseignant encadrant = etudiant.getEncadrant();
        String interlocuteur = encadrant == null ? null : encadrant.getNomComplet();
        if (!etudiant.getUser().getUsername().equals(username)) {
            interlocuteur = etudiant.getNomComplet();
        }
        return completer(new ConversationDTO(CLE_STAGE + stage.getId(), interlocuteur, stage.getSujet(),
                "/suivi/stage?id=" + stage.getId(), null, null,
                messageRepository.countByStageIdAndLuFalseAndAuteurUsernameNot(stage.getId(), username)),
                messageRepository.findFirstByStageIdOrderByDateDescIdDesc(stage.getId()));
    }

    private ConversationDTO toDTO(Personne personne) {
        boolean admin = accesMetier.estAdmin();
        boolean etudiant = personne instanceof Etudiant;
        ConversationDTO dto = new ConversationDTO();
        dto.setCle(CLE_PERSONNE + personne.getId());
        if (admin) {
            dto.setInterlocuteur(personne.getNomComplet());
            dto.setSujet(etudiant ? "Étudiant" : "Enseignant");
            dto.setLien((etudiant ? "/etudiants" : "/enseignants") + "/fiche?id=" + personne.getId());
        } else {
            dto.setInterlocuteur(ADMINISTRATION);
            dto.setSujet("Une question sur votre dossier");
        }
        dto.setNonLus(messageRepository.nonLusAdministration(personne.getId(), admin).size());
        return completer(dto, messageRepository.findFirstByPersonneIdOrderByDateDescIdDesc(personne.getId()));
    }

    private ConversationDTO completer(ConversationDTO dto, Optional<Message> dernier) {
        dernier.ifPresent(m -> {
            dto.setDernierMessage(m.getContenu());
            dto.setDate(m.getDate());
        });
        return dto;
    }

    private MessageDTO toDTO(Message e) {
        String auteur = e.getAuteur().getUsername();
        MessageDTO dto = new MessageDTO();
        dto.setId(e.getId());
        dto.setContenu(e.getContenu());
        dto.setDate(e.getDate());
        // l'auteur peut être un ancien encadrant de l'étudiant ; un administrateur n'a pas de fiche
        dto.setAuteurNom(personneRepository.findByUserUsername(auteur).map(Personne::getNomComplet)
                .orElse(ADMINISTRATION));
        dto.setDeMoi(auteur.equals(accesMetier.usernameCourant()));
        dto.setLu(e.isLu());
        return dto;
    }
}
