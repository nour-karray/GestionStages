package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Compte rendu d'une réunion réalisée.
 */
public record CompteRenduRequete(@NotBlank @Size(max = 10000) String compteRendu) {
}
