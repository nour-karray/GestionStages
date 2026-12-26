package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.model.Etudiant;

/**
 * Données saisies pour créer ou modifier un étudiant.
 * Le mot de passe est obligatoire à la création (contrôlé par le service) et ignoré en modification.
 */
public record EtudiantRequete(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank @Email @Size(max = 150) String email,
        String motDePasse,
        @NotBlank @Size(max = 30) String matricule,
        @NotBlank @Size(max = 100) String specialite,
        @NotBlank @Size(max = 100) String niveau,
        @Size(max = 20) String telephone) {

    public Etudiant versEntite() {
        return new Etudiant(nom, prenom, email, motDePasse, matricule, specialite, niveau, telephone);
    }

    @Override
    public String toString() {
        return "EtudiantRequete{email='" + email + "', matricule='" + matricule + "'}";
    }
}
