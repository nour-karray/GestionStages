package tn.iit.gestionstages.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import tn.iit.gestionstages.securite.CompteUtilisateur;

/**
 * Pages liées à la sécurité : connexion et accès refusé.
 */
@Controller
public class ConnexionController {

    @GetMapping("/web/connexion")
    public String connexion(@AuthenticationPrincipal CompteUtilisateur compte) {
        // Déjà connecté : inutile de montrer le formulaire
        return compte == null ? "web/connexion" : "redirect:/web/accueil";
    }

    // Toutes les méthodes HTTP : la page est aussi affichée après un formulaire refusé
    @RequestMapping("/web/acces-refuse")
    public String accesRefuse() {
        return "web/acces-refuse";
    }
}
