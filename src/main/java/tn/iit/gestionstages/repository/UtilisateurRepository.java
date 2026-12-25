package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.model.Utilisateur;

/**
 * Repository Spring Data JPA pour l'entité Utilisateur.
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
