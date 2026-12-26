package tn.iit.gestionstages.rest;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import tn.iit.gestionstages.dto.MotDePasseRequete;
import tn.iit.gestionstages.dto.ProfilDto;
import tn.iit.gestionstages.dto.ProfilRequete;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.ProfilService;

/**
 * API REST du profil. L'identifiant vient de la session : chacun ne modifie que son propre compte.
 */
@RestController
@RequestMapping("/api/profil")
public class ProfilRestController {

    private final ProfilService profilService;

    // Injection de dépendance par constructeur
    @Autowired
    public ProfilRestController(ProfilService profilService) {
        this.profilService = profilService;
    }

    @GetMapping
    public ProfilDto consulter(@SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return ProfilDto.depuis(profilService.consulterProfil(connecte.id()));
    }

    @PutMapping
    public ProfilDto modifier(@Valid @RequestBody ProfilRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
                              HttpSession session) {
        Utilisateur modifie = profilService.modifierProfil(connecte.id(), requete.nom(), requete.prenom(),
                requete.email(), requete.telephone(), requete.fonction());
        // La session contient le nom et l'email affichés : on la met à jour aussi
        session.setAttribute(UtilisateurConnecte.CLE_SESSION, UtilisateurConnecte.depuis(modifie));
        return ProfilDto.depuis(modifie);
    }

    @PutMapping("/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerMotDePasse(@Valid @RequestBody MotDePasseRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        profilService.changerMotDePasse(connecte.id(), requete.motDePasseActuel(), requete.nouveauMotDePasse());
    }
}
