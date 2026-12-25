package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.StatutReunion;

/**
 * Repository Spring Data JPA pour l'entité Reunion.
 */
public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    // Réunions d'un stage dans l'ordre chronologique
    Page<Reunion> findByStage_IdOrderByDateHeureAscIdAsc(Long stageId, Pageable pageable);

    // Réunions d'un stage selon leur statut
    Page<Reunion> findByStage_IdAndStatutOrderByDateHeureAscIdAsc(
            Long stageId,
            StatutReunion statut,
            Pageable pageable);

    // Réunions d'un enseignant à travers les stages qui lui sont affectés
    Page<Reunion> findByStage_Enseignant_IdOrderByDateHeureAscIdAsc(Long enseignantId, Pageable pageable);

    // Toutes les réunions d'un stage pour un statut donné (annulation des réunions planifiées
    // lors de la clôture d'un stage ; non paginée car le traitement doit être complet)
    List<Reunion> findByStage_IdAndStatut(Long stageId, StatutReunion statut);

    // Vérifie l'appartenance d'une réunion à un stage
    Optional<Reunion> findByIdAndStage_Id(Long reunionId, Long stageId);
}
