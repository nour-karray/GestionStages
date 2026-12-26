package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.model.Entreprise;

/**
 * Entreprise d'accueil renvoyée par l'API.
 */
public record EntrepriseDto(Long id, String raisonSociale, String adresse, String email,
                            String telephone, String secteurActivite) {

    public static EntrepriseDto depuis(Entreprise e) {
        return new EntrepriseDto(e.getId(), e.getRaisonSociale(), e.getAdresse(), e.getEmail(),
                e.getTelephone(), e.getSecteurActivite());
    }
}
