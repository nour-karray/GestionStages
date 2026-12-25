package tn.iit.gestionstages.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Crée le premier administrateur au démarrage si ADMIN_EMAIL et ADMIN_PASSWORD sont définis.
 * Aucun écran ne permet de créer un administrateur : sans ce compte, personne ne pourrait se connecter.
 */
@Component
@Order(1)
public class InitialisationAdmin implements CommandLineRunner {

    private static final Logger JOURNAL = LoggerFactory.getLogger(InitialisationAdmin.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String motDePasse;

    public InitialisationAdmin(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                               @Value("${app.admin.email:}") String email,
                               @Value("${app.admin.password:}") String motDePasse) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || motDePasse.isBlank()) {
            return;
        }
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        utilisateurRepository.save(new Administrateur("Administrateur", "Principal", email,
                passwordEncoder.encode(motDePasse), "Administrateur pédagogique"));
        JOURNAL.info("Compte administrateur créé : {}", email);
    }
}
