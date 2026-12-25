package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Livrable;

/**
 * Contrat métier pour le dépôt et la consultation des livrables
 * (informations ou liens) fournis par un étudiant.
 */
public interface LivrableService {

    // Dépose un livrable ; etapeId est facultatif (livrable général au stage)
    Livrable deposerLivrable(Livrable livrable, Long stageId, Long etudiantId, Long etapeId);

    Livrable consulterLivrable(Long livrableId, Long utilisateurId);

    // Tous les livrables du stage, y compris ceux sans étape associée
    Page<Livrable> listerLivrablesParStage(Long stageId, Long utilisateurId, int page, int taille);

    Page<Livrable> listerLivrablesParEtape(Long etapeId, Long utilisateurId, int page, int taille);
}
