package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Données saisies pour créer ou modifier un stage.
 * L'étudiant est choisi à la création et ne change plus ensuite (etudiantId ignoré en modification).
 */
public record StageRequete(
        @NotBlank @Size(max = 255) String sujet,
        @Size(max = 10000) String description,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull TypeStage typeStage,
        Long etudiantId,
        @NotNull Long entrepriseId) {

    // L'étudiant et l'entreprise sont chargés par le service à partir de leurs identifiants
    public Stage versEntite() {
        return new Stage(sujet, description, dateDebut, dateFin, typeStage, null, null);
    }
}
