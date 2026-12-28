package tn.iit.gestionstages.web;

import java.beans.PropertyEditorSupport;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponents;

import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.securite.UtilisateurConnecte;

/**
 * Données utilisées par le modèle commun (layout.html), ajoutées à toutes les pages web.
 */
@ControllerAdvice(basePackageClasses = DonneesCommunes.class)
public class DonneesCommunes {

    // null sur la page de connexion : le layout n'affiche alors ni menu ni bouton de déconnexion
    @ModelAttribute("utilisateur")
    public UtilisateurConnecte utilisateur(@AuthenticationPrincipal CompteUtilisateur compte) {
        return compte == null ? null : compte.getConnecte();
    }

    // Adresse de la page, pour mettre en évidence le lien actif du menu
    @ModelAttribute("adresse")
    public String adresse(HttpServletRequest requete) {
        return requete.getServletPath();
    }

    // Adresse actuelle sans le numéro de page : la pagination garde ainsi la recherche et les filtres
    @ModelAttribute("lienPage")
    public String lienPage(HttpServletRequest requete) {
        UriComponents lien = ServletUriComponentsBuilder.fromRequest(requete).replaceQueryParam("page").build();
        return lien.getPath() + "?" + (lien.getQuery() == null ? "" : lien.getQuery() + "&") + "page=";
    }

    // Un champ laissé vide dans un formulaire vaut null
    @InitBinder
    public void champsVides(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String texte) {
                setValue(texte == null || texte.isBlank() ? null : texte);
            }
        });
    }
}
