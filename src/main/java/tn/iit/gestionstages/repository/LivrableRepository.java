package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Livrable;

/**
 * Repository Spring Data JPA pour l'entité Livrable.
 */
public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    // Tous les livrables d'un stage (avec ou sans étape), les plus récents en premier
    Page<Livrable> findByStage_IdOrderByDateDepotDescIdDesc(Long stageId, Pageable pageable);

    // Livrables associés à une étape
    Page<Livrable> findByEtape_IdOrderByDateDepotDescIdDesc(Long etapeId, Pageable pageable);

    // Vérifie l'appartenance d'un livrable à un stage
    Optional<Livrable> findByIdAndStage_Id(Long livrableId, Long stageId);
}
