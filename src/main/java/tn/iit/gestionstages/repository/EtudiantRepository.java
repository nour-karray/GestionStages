package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;
import tn.iit.gestionstages.model.Etudiant;

/**
 * Repository Spring Data JPA pour l'entité Etudiant.
 */
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // Lecture avec verrou d'écriture, conservé jusqu'à la fin de la transaction.
    // Sert à sérialiser les opérations qui dépendent de l'état des stages d'un même étudiant
    // (démarrage d'un stage, désactivation du compte, création d'un stage).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Etudiant> findWithLockById(Long id);

    Optional<Etudiant> findByMatriculeIgnoreCase(String matricule);

    boolean existsByMatriculeIgnoreCase(String matricule);

    boolean existsByMatriculeIgnoreCaseAndIdNot(String matricule, Long id);

    Page<Etudiant> findBySpecialiteIgnoreCase(String specialite, Pageable pageable);

    Page<Etudiant> findByNiveauIgnoreCase(String niveau, Pageable pageable);

    // Recherche partielle insensible à la casse sur le nom, le prénom ou le matricule
    // (la couche service transmettra le même mot-clé aux trois paramètres)
    Page<Etudiant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCase(
            String nom,
            String prenom,
            String matricule,
            Pageable pageable);

    // Étudiants ayant au moins un stage encadré par l'enseignant (navigation Etudiant -> Stage -> Enseignant)
    // Distinct évite les doublons lorsqu'un étudiant a plusieurs stages avec le même enseignant
    Page<Etudiant> findDistinctByStages_Enseignant_Id(Long enseignantId, Pageable pageable);
}
