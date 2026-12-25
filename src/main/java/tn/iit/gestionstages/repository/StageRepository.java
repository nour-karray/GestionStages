package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Repository Spring Data JPA pour l'entité Stage.
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    // ===== Recherche par association =====

    // Stages actuels et historiques d'un étudiant
    Page<Stage> findByEtudiantId(Long etudiantId, Pageable pageable);

    // Tous les stages associés à un enseignant
    Page<Stage> findByEnseignantId(Long enseignantId, Pageable pageable);

    // Stages accueillis par une entreprise
    Page<Stage> findByEntrepriseId(Long entrepriseId, Pageable pageable);

    // Stages sans encadrant (quel que soit leur statut)
    Page<Stage> findByEnseignantIsNull(Pageable pageable);

    // Stages sans encadrant pour un statut donné (ex. EN_ATTENTE)
    Page<Stage> findByEnseignantIsNullAndStatut(StatutStage statut, Pageable pageable);

    // ===== Recherche par mot-clé (un critère à la fois, choisi par le service) =====

    // Recherche partielle insensible à la casse sur le sujet
    Page<Stage> findBySujetContainingIgnoreCase(String sujet, Pageable pageable);

    // Recherche sur les informations de l'étudiant
    Page<Stage> findByEtudiant_NomContainingIgnoreCase(String nom, Pageable pageable);

    Page<Stage> findByEtudiant_PrenomContainingIgnoreCase(String prenom, Pageable pageable);

    Page<Stage> findByEtudiant_MatriculeContainingIgnoreCase(String matricule, Pageable pageable);

    // Recherche sur la raison sociale de l'entreprise
    Page<Stage> findByEntreprise_RaisonSocialeContainingIgnoreCase(String raisonSociale, Pageable pageable);

    // Recherche sur les informations de l'enseignant (exclut naturellement les stages sans encadrant)
    Page<Stage> findByEnseignant_NomContainingIgnoreCase(String nom, Pageable pageable);

    Page<Stage> findByEnseignant_PrenomContainingIgnoreCase(String prenom, Pageable pageable);

    // ===== Filtres par statut et type =====

    Page<Stage> findByStatut(StatutStage statut, Pageable pageable);

    Page<Stage> findByTypeStage(TypeStage typeStage, Pageable pageable);

    // Stages d'un enseignant selon leur statut
    Page<Stage> findByEnseignantIdAndStatut(Long enseignantId, StatutStage statut, Pageable pageable);

    // Stages d'un étudiant selon leur statut
    Page<Stage> findByEtudiantIdAndStatut(Long etudiantId, StatutStage statut, Pageable pageable);

    // ===== Vérifications pour les règles de gestion (décisions dans la couche service) =====

    boolean existsByEtudiantIdAndStatut(Long etudiantId, StatutStage statut);

    // Exclut le stage en cours de modification
    boolean existsByEtudiantIdAndStatutAndIdNot(Long etudiantId, StatutStage statut, Long stageId);

    // Lecture directe en base du statut d'un stage (ne dépend pas du contexte JPA),
    // utilisée pour revérifier l'état après l'acquisition du verrou sur l'étudiant
    boolean existsByIdAndStatut(Long stageId, StatutStage statut);

    boolean existsByEntrepriseId(Long entrepriseId);

    boolean existsByEtudiantId(Long etudiantId);

    // Vérifie uniquement les affectations enregistrées dans Stage
    boolean existsByEnseignantId(Long enseignantId);

    // Stages d'un enseignant pour un statut donné (contrôle avant désactivation)
    boolean existsByEnseignantIdAndStatut(Long enseignantId, StatutStage statut);

    // ===== Consultation ciblée =====

    Optional<Stage> findByIdAndEtudiantId(Long stageId, Long etudiantId);

    Optional<Stage> findByIdAndEnseignantId(Long stageId, Long enseignantId);

    // ===== Statistiques =====

    long countByStatut(StatutStage statut);

    // Stages sans encadrant pour un statut donné (ex. EN_ATTENTE)
    long countByEnseignantIsNullAndStatut(StatutStage statut);

    long countByEntrepriseId(Long entrepriseId);

    long countByEnseignantId(Long enseignantId);

    long countByTypeStage(TypeStage typeStage);
}
