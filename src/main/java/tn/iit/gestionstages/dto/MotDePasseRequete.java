package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Changement de mot de passe : l'ancien est exigé pour prouver l'identité de l'utilisateur.
 */
public record MotDePasseRequete(@NotBlank String motDePasseActuel, @NotBlank String nouveauMotDePasse) {

    // Un record affiche tous ses champs : les mots de passe ne doivent pas apparaître dans un journal
    @Override
    public String toString() {
        return "MotDePasseRequete{}";
    }
}
