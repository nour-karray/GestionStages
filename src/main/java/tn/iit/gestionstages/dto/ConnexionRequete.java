package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Identifiants envoyés à la connexion.
 */
public record ConnexionRequete(@NotBlank String email, @NotBlank String motDePasse) {

    // Un record affiche tous ses champs : le mot de passe ne doit pas apparaître dans un journal
    @Override
    public String toString() {
        return "ConnexionRequete{email='" + email + "'}";
    }
}
