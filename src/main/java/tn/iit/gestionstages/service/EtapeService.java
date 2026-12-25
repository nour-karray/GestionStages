package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.StatutEtape;

/**
 * Contrat métier pour la gestion des étapes de progression
 * pédagogique d'un stage.
 */
public interface EtapeService {

    // Ajoute une étape (statut initial A_FAIRE, sans validateur ni date de validation)
    Etape ajouterEtape(Etape etape, Long stageId, Long enseignantId);

    // Modifie titre, description, dateEcheance ; préserve le stage, le statut, le validateur et sa date
    Etape modifierEtape(Long etapeId, Etape etape, Long enseignantId);

    // Transition A_FAIRE ou A_CORRIGER vers EN_COURS
    Etape commencerEtape(Long etapeId, Long etudiantId);

    // Transition EN_COURS vers EN_ATTENTE
    Etape soumettreEtape(Long etapeId, Long etudiantId);

    // Transition EN_ATTENTE vers VALIDEE ; enregistre le validateur et la date de validation
    Etape validerEtape(Long etapeId, Long enseignantId);

    // Transition EN_ATTENTE vers A_CORRIGER ; donnera lieu à une Observation associée à la même étape
    Etape demanderCorrection(Long etapeId, Long enseignantId, String commentaire, String recommandation);

    Etape consulterEtape(Long etapeId, Long utilisateurId);

    Page<Etape> listerEtapesParStage(Long stageId, Long utilisateurId, int page, int taille);

    Page<Etape> listerEtapesParStatut(Long stageId, Long utilisateurId, StatutEtape statut, int page, int taille);

    // (nombre d'étapes validées / nombre total d'étapes) x 100 ; retourne 0 si aucune étape
    double calculerProgressionValidee(Long stageId, Long utilisateurId);
}
