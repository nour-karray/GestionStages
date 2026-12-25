package tn.iit.gestionstages.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import tn.iit.gestionstages.dto.ConnexionRequete;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.AuthentificationService;

/**
 * Connexion par session HTTP : le navigateur renvoie ensuite le cookie JSESSIONID à chaque appel.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthentificationService authentificationService;

    // Injection de dépendance par constructeur
    @Autowired
    public AuthRestController(AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/connexion")
    public UtilisateurConnecte connecter(@Valid @RequestBody ConnexionRequete requete, HttpServletRequest http) {
        Utilisateur utilisateur = authentificationService.authentifier(requete.email(), requete.motDePasse());
        // Nouvel identifiant de session à la connexion (protection contre la fixation de session)
        http.getSession(true);
        http.changeSessionId();
        UtilisateurConnecte connecte = UtilisateurConnecte.depuis(utilisateur);
        http.getSession().setAttribute(UtilisateurConnecte.CLE_SESSION, connecte);
        return connecte;
    }

    @PostMapping("/deconnexion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deconnecter(HttpServletRequest http) {
        HttpSession session = http.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    // Permet à l'interface de retrouver l'utilisateur après un rechargement de la page
    @GetMapping("/moi")
    public UtilisateurConnecte moi(@SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return connecte;
    }
}
