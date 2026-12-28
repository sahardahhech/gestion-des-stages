package spring.stages.metier;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.dto.EtudiantDTO;
import spring.stages.model.Etudiant;

/**
 * Traitements sur les étudiants (déclarer le QUOI).
 */
public interface IEtudiantMetier {

    // ----- utilisés par les pages Thymeleaf (entités)

    // critere : champ du filtre, vide pour chercher dans tous les champs
    Page<Etudiant> rechercher(String critere, String motCle, int page);

    List<Etudiant> lister();

    Etudiant consulter(Long id);

    Etudiant creer(Etudiant etudiant);

    Etudiant modifier(Etudiant etudiant);

    void supprimer(Long id);

    // étudiants qui n'ont pas encore de stage
    List<Etudiant> listerSansStage();

    // étudiants affectés à l'enseignant connecté
    List<Etudiant> mesEtudiants();

    // ----- utilisés par l'API REST (DTO)

    List<EtudiantDTO> listerDTO();

    List<EtudiantDTO> mesEtudiantsDTO();

    EtudiantDTO consulterDTO(Long id);

    EtudiantDTO creerDTO(EtudiantDTO dto);

    EtudiantDTO modifierDTO(Long id, EtudiantDTO dto);
}
