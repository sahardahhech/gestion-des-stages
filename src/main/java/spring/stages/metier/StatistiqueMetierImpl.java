package spring.stages.metier;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.dto.StatDTO;
import spring.stages.dto.StatDetailDTO;
import spring.stages.model.StatutStage;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StatistiqueMetierImpl implements IStatistiqueMetier {

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Override
    public long nombreEtudiants() {
        return etudiantRepository.count();
    }

    @Override
    public long nombreEnseignants() {
        return enseignantRepository.count();
    }

    @Override
    public long nombreEntreprises() {
        return entrepriseRepository.count();
    }

    @Override
    public long nombreStages() {
        return stageRepository.count();
    }

    @Override
    public long nombreSansStage() {
        // un étudiant a au plus un stage
        return etudiantRepository.count() - stageRepository.count();
    }

    @Override
    public long nombreSansEncadrant() {
        return etudiantRepository.countByEncadrantIsNull();
    }

    @Override
    public List<StatDTO> parStatut() {
        List<StatDTO> stats = new ArrayList<>();
        // tous les statuts sont affichés, même ceux à 0
        for (StatutStage statut : StatutStage.values()) {
            stats.add(new StatDTO(statut.getLibelle(), stageRepository.countByStatut(statut)));
        }
        return stats;
    }

    @Override
    public List<StatDetailDTO> parEntreprise() {
        List<StatDetailDTO> stats = new ArrayList<>();
        for (Object[] ligne : stageRepository.compterParEntreprise()) {
            stats.add(new StatDetailDTO((String) ligne[0], (Long) ligne[1], (Long) ligne[2], (Long) ligne[3]));
        }
        return stats;
    }

    @Override
    public List<StatDetailDTO> parEnseignant() {
        List<StatDetailDTO> stats = new ArrayList<>();
        for (Object[] ligne : stageRepository.compterParEnseignant()) {
            stats.add(new StatDetailDTO(ligne[0] + " " + ligne[1],
                    (Long) ligne[2], (Long) ligne[3], (Long) ligne[4]));
        }
        StatDetailDTO sansEncadrant = new StatDetailDTO("Sans encadrant",
                stageRepository.countByEtudiantEncadrantIsNullAndStatut(StatutStage.EN_ATTENTE),
                stageRepository.countByEtudiantEncadrantIsNullAndStatut(StatutStage.EN_COURS),
                stageRepository.countByEtudiantEncadrantIsNullAndStatut(StatutStage.TERMINE));
        if (sansEncadrant.getNombre() > 0) {
            stats.add(sansEncadrant);
        }
        return stats;
    }
}
