package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Enseignant;

/**
 * Données saisies pour créer ou modifier un enseignant.
 * Le mot de passe est obligatoire à la création (contrôlé par le service) et ignoré en modification.
 */
public record EnseignantRequete(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank @Email @Size(max = 150) String email,
        String motDePasse,
        @Size(max = 100) String grade,
        @NotBlank @Size(max = 100) String departement,
        @Size(max = 20) String telephone) {

    public Enseignant versEntite() {
        return new Enseignant(nom, prenom, email, motDePasse, grade, departement, telephone);
    }

    @Override
    public String toString() {
        return "EnseignantRequete{email='" + email + "'}";
    }
}
