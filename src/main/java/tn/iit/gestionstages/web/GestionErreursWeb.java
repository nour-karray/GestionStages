package tn.iit.gestionstages.web;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.securite.CompteUtilisateur;

/**
 * Affiche une page d'erreur lisible pour les contrôleurs web (l'API a la sienne : GestionErreursRest).
 */
@ControllerAdvice(basePackageClasses = GestionErreursWeb.class)
public class GestionErreursWeb {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public String introuvable(RessourceIntrouvableException e, @AuthenticationPrincipal CompteUtilisateur compte,
                              HttpServletResponse reponse, Model model) {
        return page(HttpStatus.NOT_FOUND, e.getMessage(), compte, reponse, model);
    }

    @ExceptionHandler(AccesMetierRefuseException.class)
    public String accesRefuse(AccesMetierRefuseException e, @AuthenticationPrincipal CompteUtilisateur compte,
                              HttpServletResponse reponse, Model model) {
        return page(HttpStatus.FORBIDDEN, e.getMessage(), compte, reponse, model);
    }

    // Adresse modifiée à la main : /web/admin/stages/abc ou ?page=-1
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, RegleMetierException.class})
    public String adresseInvalide(Exception e, @AuthenticationPrincipal CompteUtilisateur compte,
                                  HttpServletResponse reponse, Model model) {
        String message = e instanceof RegleMetierException ? e.getMessage() : "L'adresse demandée n'est pas valide";
        return page(HttpStatus.BAD_REQUEST, message, compte, reponse, model);
    }

    // Deux personnes ont enregistré la même donnée au même moment
    @ExceptionHandler(DataAccessException.class)
    public String conflit(DataAccessException e, @AuthenticationPrincipal CompteUtilisateur compte,
                          HttpServletResponse reponse, Model model) {
        return page(HttpStatus.CONFLICT, "Cette donnée existe déjà, est utilisée ou vient d'être modifiée. "
                + "Rechargez la page puis recommencez.", compte, reponse, model);
    }

    // DonneesCommunes ne s'applique pas aux pages d'erreur : on ajoute ici ce que le layout utilise
    private String page(HttpStatus statut, String message, CompteUtilisateur compte, HttpServletResponse reponse,
                        Model model) {
        reponse.setStatus(statut.value());
        model.addAttribute("utilisateur", compte == null ? null : compte.getConnecte());
        model.addAttribute("adresse", "");
        model.addAttribute("message", message);
        return "web/erreur";
    }
}
