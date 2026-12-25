package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Avancement;

/**
 * Repository Spring Data JPA pour l'entité Avancement.
 */
public interface AvancementRepository extends JpaRepository<Avancement, Long> {

    // Historique des déclarations, les plus récentes en premier
    Page<Avancement> findByStage_IdOrderByDateDeclarationDescIdDesc(Long stageId, Pageable pageable);

    // Dernière déclaration d'avancement d'un stage (Optional vide si aucune déclaration)
    Optional<Avancement> findFirstByStage_IdOrderByDateDeclarationDescIdDesc(Long stageId);
}
