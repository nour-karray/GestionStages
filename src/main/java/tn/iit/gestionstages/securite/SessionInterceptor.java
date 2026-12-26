package tn.iit.gestionstages.securite;

import java.util.Arrays;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.IdentifiantsInvalidesException;
import tn.iit.gestionstages.service.AuthentificationService;

/**
 * Vérifie, avant chaque appel à l'API, que l'utilisateur est connecté, que son compte est
 * toujours actif et que son rôle est autorisé. Les exceptions sont traduites par GestionErreursRest.
 */
@Component
public class SessionInterceptor implements HandlerInterceptor {

    private final AuthentificationService authentificationService;

    // Injection de dépendance par constructeur
    @Autowired
    public SessionInterceptor(AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Ressource inexistante : on laisse Spring répondre 404
        if (!(handler instanceof HandlerMethod methode)) {
            return true;
        }
        HttpSession session = request.getSession(false);
        UtilisateurConnecte connecte = session == null ? null
                : (UtilisateurConnecte) session.getAttribute(UtilisateurConnecte.CLE_SESSION);
        if (connecte == null) {
            throw new IdentifiantsInvalidesException("Connexion requise");
        }
        // Un compte désactivé par l'administrateur perd l'accès immédiatement
        if (!authentificationService.estActif(connecte.id())) {
            session.invalidate();
            throw new IdentifiantsInvalidesException("Votre compte n'est plus actif");
        }
        RolesAutorises regle = trouverRegle(methode);
        if (regle != null && !Arrays.asList(regle.value()).contains(connecte.role())) {
            throw new AccesMetierRefuseException("Votre rôle ne permet pas cette opération");
        }
        return true;
    }

    private RolesAutorises trouverRegle(HandlerMethod methode) {
        RolesAutorises regle = methode.getMethodAnnotation(RolesAutorises.class);
        if (regle != null) {
            return regle;
        }
        return AnnotatedElementUtils.findMergedAnnotation(methode.getBeanType(), RolesAutorises.class);
    }
}
