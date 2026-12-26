package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Reunion;

/**
 * Données saisies pour planifier ou modifier une réunion.
 */
public record ReunionRequete(
        @NotBlank @Size(max = 200) String objet,
        @NotNull LocalDateTime dateHeure,
        @Size(max = 500) String lieu) {

    public Reunion versEntite() {
        return new Reunion(objet, dateHeure, lieu, null);
    }
}
