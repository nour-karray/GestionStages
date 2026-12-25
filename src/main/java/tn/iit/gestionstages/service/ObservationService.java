package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Observation;

/**
 * Contrat métier pour les observations et recommandations rédigées
 * par un enseignant sur un stage, consultables par l'étudiant.
 */
public interface ObservationService {

    // Ajoute une observation ; etapeId est facultatif (observation générale au stage)
    Observation ajouterObservation(Long stageId, Long enseignantId, Long etapeId, String commentaire, String recommandation);

    Observation consulterObservation(Long observationId, Long utilisateurId);

    Page<Observation> listerObservationsParStage(Long stageId, Long utilisateurId, int page, int taille);

    Page<Observation> listerObservationsParEtape(Long etapeId, Long utilisateurId, int page, int taille);

    // Observations dont l'enseignant est l'auteur réel (auteur historique, indépendant de Stage.enseignant)
    Page<Observation> listerObservationsParEnseignant(Long enseignantId, int page, int taille);
}
