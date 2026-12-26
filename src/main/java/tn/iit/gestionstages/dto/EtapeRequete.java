package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Etape;

/**
 * Données saisies pour créer ou modifier une étape.
 */
public record EtapeRequete(
        @NotBlank @Size(max = 200) String titre,
        @Size(max = 10000) String description,
        LocalDate dateEcheance) {

    public Etape versEntite() {
        return new Etape(titre, description, dateEcheance, null);
    }
}
