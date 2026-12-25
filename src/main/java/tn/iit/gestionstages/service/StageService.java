package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Contrat métier central pour la gestion des stages.
 */
public interface StageService {

    // ===== Gestion principale =====

    // Crée un stage EN_ATTENTE sans encadrant pour l'étudiant et l'entreprise donnés
    Stage ajouterStage(Stage stage, Long etudiantId, Long entrepriseId);

    // Modification générale : ne touche ni à l'étudiant, ni à l'enseignant, ni au statut
    Stage modifierStage(Long id, Stage stage, Long entrepriseId);

    Stage consulterStage(Long id);

    Page<Stage> listerStages(int page, int taille);

    // Stages EN_ATTENTE sans enseignant, restant à affecter
    Page<Stage> listerStagesSansEncadrant(int page, int taille);

    // ===== Affectation des enseignants =====

    // Première affectation : le stage reste EN_ATTENTE
    Stage affecterEnseignant(Long stageId, Long enseignantId);

    // Remplace l'encadrant courant du stage (EN_ATTENTE ou EN_COURS).
    // Les anciennes observations et validations sont conservées, mais le changement d'encadrant n'est pas historisé.
    Stage reaffecterEnseignant(Long stageId, Long nouvelEnseignantId);

    // ===== Cycle de vie =====

    // EN_ATTENTE vers EN_COURS
    Stage demarrerStage(Long stageId);

    // EN_COURS vers TERMINE
    Stage terminerStage(Long stageId);

    // EN_ATTENTE ou EN_COURS vers ANNULE (aucune suppression physique)
    Stage annulerStage(Long stageId);

    // ===== Consultations selon les acteurs =====

    Page<Stage> listerStagesParEtudiant(Long etudiantId, int page, int taille);

    Page<Stage> listerStagesParEnseignant(Long enseignantId, int page, int taille);

    Page<Stage> listerStagesParEntreprise(Long entrepriseId, int page, int taille);

    // Vérifie que le stage appartient bien à l'étudiant
    Stage consulterStageEtudiant(Long stageId, Long etudiantId);

    // Vérifie que l'enseignant est bien affecté à ce stage
    Stage consulterStageEnseignant(Long stageId, Long enseignantId);

    // ===== Recherche et filtrage =====

    /**
     * Recherche des stages selon un critère explicite.
     * Critères autorisés : sujet, nomEtudiant, prenomEtudiant, matricule,
     * entreprise, nomEnseignant, prenomEnseignant.
     */
    Page<Stage> rechercherStages(String critere, String mc, int page, int taille);

    Page<Stage> listerStagesParStatut(StatutStage statut, int page, int taille);

    Page<Stage> listerStagesParType(TypeStage typeStage, int page, int taille);

    Page<Stage> listerStagesParEnseignantEtStatut(Long enseignantId, StatutStage statut, int page, int taille);

    Page<Stage> listerStagesParEtudiantEtStatut(Long etudiantId, StatutStage statut, int page, int taille);
}
