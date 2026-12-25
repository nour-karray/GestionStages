package tn.iit.gestionstages.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Enseignant;

/**
 * Repository Spring Data JPA pour l'entité Enseignant.
 */
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    // Recherche partielle insensible à la casse sur le nom ou le prénom
    // (la couche service transmettra le même mot-clé aux deux paramètres)
    Page<Enseignant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
            String nom,
            String prenom,
            Pageable pageable);

    Page<Enseignant> findByDepartementIgnoreCase(String departement, Pageable pageable);

    Page<Enseignant> findByActifTrue(Pageable pageable);
}
