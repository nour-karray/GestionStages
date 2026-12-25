package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.model.Enseignant;

/**
 * Enseignant renvoyé par l'API. Le mot de passe, même haché, n'est jamais exposé.
 */
public record EnseignantDto(Long id, String nom, String prenom, String email, boolean actif,
                            String grade, String departement, String telephone) {

    public static EnseignantDto depuis(Enseignant e) {
        return new EnseignantDto(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.isActif(),
                e.getGrade(), e.getDepartement(), e.getTelephone());
    }
}
