package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Enseignant;

/**
 * Contrat métier pour la gestion des enseignants.
 */
public interface EnseignantService {

    Enseignant ajouterEnseignant(Enseignant enseignant);

    Enseignant modifierEnseignant(Long id, Enseignant enseignant);

    Enseignant consulterEnseignant(Long id);

    Page<Enseignant> listerEnseignants(int page, int taille);

    // Recherche par nom ou prénom
    Page<Enseignant> rechercherEnseignants(String mc, int page, int taille);

    Page<Enseignant> listerEnseignantsParDepartement(String departement, int page, int taille);

    // Enseignants actifs, utilisés lors de l'affectation des encadrants
    Page<Enseignant> listerEnseignantsActifs(int page, int taille);

    // Désactive le compte en conservant stages, observations et validations
    void desactiverEnseignant(Long id);

    // Suppression physique refusée si l'enseignant possède un historique pédagogique
    void supprimerEnseignant(Long id);
}
