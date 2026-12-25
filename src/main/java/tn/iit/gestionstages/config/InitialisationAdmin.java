package tn.iit.gestionstages.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.service.AuthentificationService;

/**
 * Crée le premier administrateur au démarrage si ADMIN_EMAIL et ADMIN_PASSWORD sont définis.
 * Aucun écran ne permet de créer un administrateur : sans ce compte, personne ne pourrait se connecter.
 */
@Component
@Order(1)
public class InitialisationAdmin implements CommandLineRunner {

    private static final Logger JOURNAL = LoggerFactory.getLogger(InitialisationAdmin.class);

    private final AuthentificationService authentificationService;
    private final String email;
    private final String motDePasse;

    // Injection de dépendance par constructeur
    @Autowired
    public InitialisationAdmin(AuthentificationService authentificationService,
                               @Value("${app.admin.email:}") String email,
                               @Value("${app.admin.password:}") String motDePasse) {
        this.authentificationService = authentificationService;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || motDePasse.isBlank()) {
            return;
        }
        if (authentificationService.emailExiste(email)) {
            return;
        }
        authentificationService.creerAdministrateur(new Administrateur("Administrateur", "Principal", email,
                motDePasse, "Administrateur pédagogique"));
        JOURNAL.info("Compte administrateur créé : {}", email);
    }
}
