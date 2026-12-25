package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.StatutEtape;

/**
 * Repository Spring Data JPA pour l'entité Etape.
 */
public interface EtapeRepository extends JpaRepository<Etape, Long> {

    // Étapes d'un stage (le tri est fourni par le Pageable)
    Page<Etape> findByStage_Id(Long stageId, Pageable pageable);

    // Étapes d'un stage selon leur statut
    Page<Etape> findByStage_IdAndStatut(Long stageId, StatutEtape statut, Pageable pageable);

    // Vérifie l'appartenance d'une étape à un stage
    Optional<Etape> findByIdAndStage_Id(Long etapeId, Long stageId);

    // Nombre total d'étapes d'un stage
    long countByStage_Id(Long stageId);

    // Nombre d'étapes d'un stage pour un statut donné (ex. VALIDEE)
    long countByStage_IdAndStatut(Long stageId, StatutEtape statut);

    // Vérifie si l'enseignant a validé au moins une étape
    boolean existsByValidePar_Id(Long enseignantId);
}
