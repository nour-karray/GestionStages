package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Observation de l'encadrant. Sert aussi à demander la correction d'une étape (etapeId est alors ignoré).
 */
public record ObservationRequete(
        @NotBlank @Size(max = 10000) String commentaire,
        @Size(max = 10000) String recommandation,
        Long etapeId) {
}
