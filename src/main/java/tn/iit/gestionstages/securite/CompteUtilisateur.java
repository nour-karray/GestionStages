package tn.iit.gestionstages.securite;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import tn.iit.gestionstages.model.Utilisateur;

/**
 * Compte tel que Spring Security le conserve dans la session des pages web.
 */
public class CompteUtilisateur implements UserDetails, CredentialsContainer {

    private static final long serialVersionUID = 1L;

    private final UtilisateurConnecte connecte;
    private final boolean actif;
    private String motDePasse;

    public CompteUtilisateur(Utilisateur utilisateur) {
        this.connecte = UtilisateurConnecte.depuis(utilisateur);
        this.actif = utilisateur.isActif();
        this.motDePasse = utilisateur.getMotDePasse();
    }

    // Identifiant, nom et rôle de l'utilisateur, pour les contrôleurs et les pages
    public UtilisateurConnecte getConnecte() {
        return connecte;
    }

    // Spring Security attend le préfixe ROLE_ : hasRole("ENSEIGNANT") cherche ROLE_ENSEIGNANT
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + connecte.role().name()));
    }

    @Override
    public String getUsername() {
        return connecte.email();
    }

    @Override
    public String getPassword() {
        return motDePasse;
    }

    @Override
    public boolean isEnabled() {
        return actif;
    }

    // Appelée après la connexion : le hash du mot de passe n'est pas gardé en session
    @Override
    public void eraseCredentials() {
        motDePasse = null;
    }
}
