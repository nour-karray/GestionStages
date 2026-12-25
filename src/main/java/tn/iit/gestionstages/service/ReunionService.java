package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.StatutReunion;

/**
 * Contrat métier pour la gestion des réunions de suivi d'un stage.
 */
public interface ReunionService {

    // Planifie une réunion (statut initial PLANIFIEE) pour le stage et l'enseignant donnés
    Reunion planifierReunion(Reunion reunion, Long stageId, Long enseignantId);

    // Modifie l'objet, la date/heure ou le lieu ; préserve le stage et le statut
    Reunion modifierReunion(Long reunionId, Reunion reunion, Long enseignantId);

    // Transition PLANIFIEE vers ANNULEE, historique conservé
    Reunion annulerReunion(Long reunionId, Long enseignantId);

    // Renseigne le compte rendu et fait passer la réunion de PLANIFIEE à REALISEE
    Reunion enregistrerCompteRendu(Long reunionId, Long enseignantId, String compteRendu);

    Reunion consulterReunion(Long reunionId, Long utilisateurId);

    // Si statut est null, retourne toutes les réunions du stage ; sinon filtre par statut
    Page<Reunion> listerReunionsParStage(Long stageId, Long utilisateurId, StatutReunion statut, int page, int taille);

    // Réunions des stages affectés à l'enseignant (navigation Reunion -> Stage -> Enseignant)
    Page<Reunion> listerReunionsParEnseignant(Long enseignantId, int page, int taille);
}
