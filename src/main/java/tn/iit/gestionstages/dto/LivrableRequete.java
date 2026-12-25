package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Livrable;

/**
 * Livrable déposé par l'étudiant : une description, un lien, ou les deux. etapeId est facultatif.
 */
public record LivrableRequete(
        @NotBlank @Size(max = 200) String titre,
        @Size(max = 10000) String description,
        @Size(max = 2048) String lien,
        Long etapeId) {

    public Livrable versEntite() {
        return new Livrable(titre, description, lien, null, null);
    }
}
