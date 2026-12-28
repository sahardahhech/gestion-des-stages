package spring.stages.metier;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.dto.EnseignantDTO;
import spring.stages.model.Enseignant;

/**
 * Traitements sur les enseignants (déclarer le QUOI).
 */
public interface IEnseignantMetier {

    // ----- utilisés par les pages Thymeleaf (entités)

    Page<Enseignant> rechercher(String motCle, int page);

    List<Enseignant> lister();

    Enseignant consulter(Long id);

    Enseignant creer(Enseignant enseignant);

    Enseignant modifier(Enseignant enseignant);

    void supprimer(Long id);

    // ----- utilisés par l'API REST (DTO)

    List<EnseignantDTO> listerDTO();

    EnseignantDTO consulterDTO(Long id);

    EnseignantDTO creerDTO(EnseignantDTO dto);

    EnseignantDTO modifierDTO(Long id, EnseignantDTO dto);
}
