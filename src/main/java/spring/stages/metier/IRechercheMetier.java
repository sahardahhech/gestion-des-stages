package spring.stages.metier;

import java.util.List;
import java.util.Optional;

import spring.stages.dto.ResultatDTO;

/**
 * Recherche de la barre du haut, dans les données que l'utilisateur connecté a le droit de voir.
 */
public interface IRechercheMetier {

    // Tous les mots doivent être trouvés, sans tenir compte des accents ni des majuscules.
    List<ResultatDTO> rechercher(String motCle);

    // Résultat à ouvrir directement : le seul trouvé, ou le seul dont le titre est exactement le texte cherché.
    Optional<ResultatDTO> choisir(String motCle, List<ResultatDTO> resultats);
}
