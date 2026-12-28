package spring.stages.metier;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.dto.EntrepriseDTO;
import spring.stages.model.Entreprise;

/**
 * Traitements sur les entreprises (déclarer le QUOI).
 */
public interface IEntrepriseMetier {

    // ----- utilisés par les pages Thymeleaf (entités)

    Page<Entreprise> rechercher(String motCle, int page);

    List<Entreprise> lister();

    Entreprise consulter(Long id);

    Entreprise creer(Entreprise entreprise);

    Entreprise modifier(Entreprise entreprise);

    void supprimer(Long id);

    // ----- utilisés par l'API REST (DTO)

    List<EntrepriseDTO> listerDTO();

    EntrepriseDTO consulterDTO(Long id);

    EntrepriseDTO creerDTO(EntrepriseDTO dto);

    EntrepriseDTO modifierDTO(Long id, EntrepriseDTO dto);
}
