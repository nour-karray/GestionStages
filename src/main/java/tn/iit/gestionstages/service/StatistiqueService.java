package tn.iit.gestionstages.service;

import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Contrat métier pour les statistiques administratives
 * relatives à la gestion des stages.
 */
public interface StatistiqueService {

    // Statistiques générales

    // Inclut les comptes désactivés
    long compterEtudiants();

    // Inclut les comptes désactivés
    long compterEnseignants();

    long compterEntreprises();

    long compterStages();

    // Répartition des stages

    long compterStagesParStatut(StatutStage statut);

    long compterStagesParType(TypeStage typeStage);

    // Nombre de stages EN_ATTENTE qui ne possèdent pas encore d'enseignant encadrant
    long compterStagesSansEncadrant();

    long compterStagesParEntreprise(Long entrepriseId);

    long compterStagesParEnseignant(Long enseignantId);
}
