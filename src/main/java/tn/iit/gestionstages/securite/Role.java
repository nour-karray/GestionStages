package tn.iit.gestionstages.securite;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Utilisateur;

/**
 * Rôle d'un utilisateur, déduit de son sous-type dans l'héritage JOINED.
 */
public enum Role {
    ADMINISTRATEUR,
    ENSEIGNANT,
    ETUDIANT;

    public static Role de(Utilisateur utilisateur) {
        if (utilisateur instanceof Administrateur) {
            return ADMINISTRATEUR;
        }
        if (utilisateur instanceof Enseignant) {
            return ENSEIGNANT;
        }
        return ETUDIANT;
    }
}
