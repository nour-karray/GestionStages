package tn.iit.gestionstages.securite;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import tn.iit.gestionstages.service.AuthentificationService;

/**
 * Ferme la session web d'un compte que l'administrateur vient de désactiver.
 * Ce n'est pas un @Component : il ne doit agir que sur les pages web, pas sur l'API.
 */
public class CompteActifFilter extends OncePerRequestFilter {

    private final AuthentificationService authentificationService;

    public CompteActifFilter(AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chaine)
            throws ServletException, IOException {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification != null && authentification.getPrincipal() instanceof CompteUtilisateur compte
                && !authentificationService.estActif(compte.getConnecte().id())) {
            new SecurityContextLogoutHandler().logout(request, response, authentification);
            response.sendRedirect(request.getContextPath() + "/web/connexion?desactive");
            return;
        }
        chaine.doFilter(request, response);
    }
}
