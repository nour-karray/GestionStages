package tn.iit.gestionstages.securite;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Permet à Spring Security de retrouver un compte dans la base à partir de l'email saisi.
 */
@Service
public class CompteUtilisateurService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    // Injection de dépendance par constructeur
    @Autowired
    public CompteUtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
                .map(CompteUtilisateur::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable"));
    }
}
