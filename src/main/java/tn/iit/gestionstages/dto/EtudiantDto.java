package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.model.Etudiant;

/**
 * Étudiant renvoyé par l'API. Le mot de passe, même haché, n'est jamais exposé.
 */
public record EtudiantDto(Long id, String nom, String prenom, String email, boolean actif,
                          String matricule, String specialite, String niveau, String telephone) {

    public static EtudiantDto depuis(Etudiant e) {
        return new EtudiantDto(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.isActif(),
                e.getMatricule(), e.getSpecialite(), e.getNiveau(), e.getTelephone());
    }
}
