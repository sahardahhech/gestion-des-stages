package spring.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import spring.stages.model.Message;
import spring.stages.model.Personne;

/**
 * Accès aux messages des conversations.
 */
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByStageIdOrderByDateAscIdAsc(Long stageId);

    Optional<Message> findFirstByStageIdOrderByDateDescIdDesc(Long stageId);

    // messages reçus et pas encore lus : ceux que l'utilisateur n'a pas écrits
    List<Message> findByStageIdAndLuFalseAndAuteurUsernameNot(Long stageId, String username);

    long countByStageIdAndLuFalseAndAuteurUsernameNot(Long stageId, String username);

    // dans toutes les conversations de l'étudiant ou de l'encadrant
    @Query("select count(m) from Message m left join m.stage.etudiant.encadrant n "
            + "where m.lu = false and m.auteur.username <> :username "
            + "and (m.stage.etudiant.user.username = :username or n.user.username = :username)")
    long compterNonLus(@Param("username") String username);

    // ----- conversations avec l'administration

    List<Message> findByPersonneIdOrderByDateAscIdAsc(Long personneId);

    Optional<Message> findFirstByPersonneIdOrderByDateDescIdDesc(Long personneId);

    // Un message est « de la personne » ou « de l'administration » (plusieurs administrateurs possibles) :
    // lecteurAdmin dit de quel côté est le lecteur, qui reçoit les messages de l'autre côté.
    @Query("select m from Message m where m.personne.id = :personneId and m.lu = false "
            + "and ((:lecteurAdmin = true and m.auteur = m.personne.user) "
            + "or (:lecteurAdmin = false and m.auteur <> m.personne.user))")
    List<Message> nonLusAdministration(@Param("personneId") Long personneId,
            @Param("lecteurAdmin") boolean lecteurAdmin);

    // tous les messages non lus reçus par l'administration
    @Query("select count(m) from Message m where m.lu = false and m.auteur = m.personne.user")
    long compterNonLusPourAdministration();

    // personnes qui ont une conversation avec l'administration
    @Query("select distinct m.personne from Message m where m.personne is not null")
    List<Personne> findPersonnesEnConversation();

    void deleteByPersonneId(Long personneId);

    void deleteByAuteurUsername(String username);
}
