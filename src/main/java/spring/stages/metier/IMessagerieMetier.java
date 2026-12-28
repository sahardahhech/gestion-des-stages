package spring.stages.metier;

import java.util.List;

import spring.stages.dto.ConversationDTO;
import spring.stages.dto.MessageDTO;
import spring.stages.model.Personne;

/**
 * Messagerie. Une conversation est désignée par sa clé :
 * « stage-3 » entre l'étudiant du stage 3 et son encadrant,
 * « personne-12 » entre la personne 12 et l'administration.
 */
public interface IMessagerieMetier {

    // conversations de l'utilisateur connecté, la plus récente en premier
    List<ConversationDTO> conversations();

    ConversationDTO conversation(String cle);

    // personnes à qui l'administrateur peut écrire ; vide pour les autres rôles
    List<Personne> correspondants();

    // du plus ancien au plus récent
    List<MessageDTO> messages(String cle);

    // marque les messages reçus comme lus
    void lire(String cle);

    MessageDTO envoyer(String cle, String contenu);
}
