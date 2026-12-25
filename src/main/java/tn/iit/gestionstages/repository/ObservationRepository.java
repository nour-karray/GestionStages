package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Observation;

/**
 * Repository Spring Data JPA pour l'entité Observation.
 */
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    // Observations d'un stage, les plus récentes en premier
    Page<Observation> findByStage_IdOrderByDateCreationDescIdDesc(Long stageId, Pageable pageable);

    // Observations rédigées par un enseignant (auteur réel conservé même après un changement d'encadrant)
    Page<Observation> findByEnseignant_IdOrderByDateCreationDescIdDesc(Long enseignantId, Pageable pageable);

    // Observations associées à une étape
    Page<Observation> findByEtape_IdOrderByDateCreationDescIdDesc(Long etapeId, Pageable pageable);

    // Vérifie l'appartenance d'une observation à un stage
    Optional<Observation> findByIdAndStage_Id(Long observationId, Long stageId);

    // Vérifie si l'enseignant est l'auteur d'au moins une observation
    boolean existsByEnseignant_Id(Long enseignantId);
}
