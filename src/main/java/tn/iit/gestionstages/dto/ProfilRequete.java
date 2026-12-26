package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Champs que l'utilisateur peut modifier lui-même. Le matricule, la spécialité, le niveau, le grade et
 * le département n'y figurent pas : ils sont gérés par l'administrateur.
 * telephone concerne l'étudiant et l'enseignant, fonction l'administrateur.
 */
public record ProfilRequete(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 20) String telephone,
        @Size(max = 100) String fonction) {
}
