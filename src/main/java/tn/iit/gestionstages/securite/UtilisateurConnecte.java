package tn.iit.gestionstages.securite;

import java.io.Serializable;

import tn.iit.gestionstages.model.Utilisateur;

/**
 * Utilisateur conservé dans la session HTTP après la connexion, et renvoyé au client par /api/auth.
 */
public record UtilisateurConnecte(Long id, String nom, String prenom, String email, Role role)
        implements Serializable {

    // Nom de l'attribut de session, à réutiliser par les contrôleurs MVC (Thymeleaf)
    public static final String CLE_SESSION = "utilisateurConnecte";

    public static UtilisateurConnecte depuis(Utilisateur u) {
        return new UtilisateurConnecte(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), Role.de(u));
    }
}
