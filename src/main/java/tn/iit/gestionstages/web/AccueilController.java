package tn.iit.gestionstages.web;

import org.springframework.core.io.ClassPathResource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.securite.CompteUtilisateur;

/**
 * Accueil des pages web : dirige chaque utilisateur vers l'espace de son rôle
 * (TableauDeBordController, EspaceEnseignantController ou EspaceEtudiantController).
 */
@Controller
public class AccueilController {

    @GetMapping("/")
    public String racine() {
        return "redirect:/web";
    }

    // Page publique : un seul lien pour ouvrir l'interface SSR (/web/accueil) ou l'interface CSR (/app)
    @GetMapping("/web")
    public String projet(Model model) {
        // L'interface CSR n'existe qu'après "npm run build" (elle est déjà construite dans l'image Docker)
        model.addAttribute("csrDisponible", new ClassPathResource("static/app/index.html").exists());
        return "web/projet";
    }

    @GetMapping("/web/accueil")
    public String accueil(@AuthenticationPrincipal CompteUtilisateur compte) {
        return switch (compte.getConnecte().role()) {
            case ADMINISTRATEUR -> "redirect:/web/admin";
            case ENSEIGNANT -> "redirect:/web/enseignant";
            case ETUDIANT -> "redirect:/web/etudiant";
        };
    }
}
