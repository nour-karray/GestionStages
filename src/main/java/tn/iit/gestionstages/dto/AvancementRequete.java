package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Avancement déclaré par l'étudiant.
 */
public record AvancementRequete(
        @NotBlank @Size(max = 10000) String description,
        @NotNull @Min(0) @Max(100) Integer pourcentage) {
}
