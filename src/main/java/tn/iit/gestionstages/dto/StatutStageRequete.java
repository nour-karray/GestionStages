package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotNull;

import tn.iit.gestionstages.model.StatutStage;

/**
 * Nouveau statut demandé pour un stage.
 */
public record StatutStageRequete(@NotNull StatutStage statut) {
}
