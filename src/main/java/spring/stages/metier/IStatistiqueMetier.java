package spring.stages.metier;

import java.util.List;

import spring.stages.dto.StatDTO;
import spring.stages.dto.StatDetailDTO;

/**
 * Statistiques sur les stages, calculées à partir de la base.
 */
public interface IStatistiqueMetier {

    // ----- totaux du tableau de bord

    long nombreEtudiants();

    long nombreEnseignants();

    long nombreEntreprises();

    long nombreStages();

    // étudiants à traiter par l'administrateur
    long nombreSansStage();

    long nombreSansEncadrant();

    // ----- répartitions

    List<StatDTO> parStatut();

    List<StatDetailDTO> parEntreprise();

    List<StatDetailDTO> parEnseignant();
}
