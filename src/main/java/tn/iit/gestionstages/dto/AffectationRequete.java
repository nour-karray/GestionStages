package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Enseignant à affecter à un stage.
 */
public record AffectationRequete(@NotNull Long enseignantId) {
}
