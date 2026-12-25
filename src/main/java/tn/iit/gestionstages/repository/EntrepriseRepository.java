package tn.iit.gestionstages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Entreprise;

/**
 * Repository Spring Data JPA pour l'entité Entreprise.
 */
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Page<Entreprise> findByRaisonSocialeContainingIgnoreCase(String raisonSociale, Pageable pageable);

    Page<Entreprise> findBySecteurActiviteIgnoreCase(String secteurActivite, Pageable pageable);
}
