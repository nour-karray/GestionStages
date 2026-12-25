package tn.iit.gestionstages.dto;

import java.util.Map;

import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Statistiques du tableau de bord de l'administrateur.
 */
public record StatistiquesDto(long etudiants, long enseignants, long entreprises, long stages,
                              long stagesSansEncadrant, Map<StatutStage, Long> stagesParStatut,
                              Map<TypeStage, Long> stagesParType) {
}
