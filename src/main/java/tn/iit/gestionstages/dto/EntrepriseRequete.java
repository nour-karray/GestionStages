package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Entreprise;

/**
 * Données saisies pour créer ou modifier une entreprise.
 */
public record EntrepriseRequete(
        @NotBlank @Size(max = 150) String raisonSociale,
        @Size(max = 255) String adresse,
        @Email @Size(max = 150) String email,
        @Size(max = 20) String telephone,
        @Size(max = 100) String secteurActivite) {

    public Entreprise versEntite() {
        return new Entreprise(raisonSociale, adresse, email, telephone, secteurActivite);
    }
}
