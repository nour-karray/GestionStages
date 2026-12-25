package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Entreprise;

/**
 * Contrat métier pour la gestion des entreprises.
 */
public interface EntrepriseService {

    Entreprise ajouterEntreprise(Entreprise entreprise);

    Entreprise modifierEntreprise(Long id, Entreprise entreprise);

    Entreprise consulterEntreprise(Long id);

    Page<Entreprise> listerEntreprises(int page, int taille);

    // Recherche par raison sociale
    Page<Entreprise> rechercherEntreprises(String mc, int page, int taille);

    Page<Entreprise> listerEntreprisesParSecteurActivite(String secteurActivite, int page, int taille);

    // Suppression physique refusée si l'entreprise est utilisée par un stage
    void supprimerEntreprise(Long id);
}
