package tn.iit.gestionstages.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import tn.iit.gestionstages.securite.CompteActifFilter;
import tn.iit.gestionstages.service.AuthentificationService;

/**
 * Sécurité des pages Thymeleaf avec Spring Security, en mode stateful (session HTTP).
 * Elle ne concerne que /web/** : l'API REST (/api) et React (/app) gardent leur propre contrôle, SessionInterceptor.
 * Elle est ignorée quand l'application démarre sans serveur web, comme dans StageConcurrencyMysqlTest.
 */
@Configuration
@ConditionalOnWebApplication
@EnableWebSecurity
public class SecuriteWebConfig {

    @Bean
    public SecurityFilterChain securiteWeb(HttpSecurity http, AuthentificationService authentificationService)
            throws Exception {
        http
            .securityMatcher("/web/**")
            // Chaque rôle a son espace ; le reste demande seulement d'être connecté
            .authorizeHttpRequests(acces -> acces
                .requestMatchers("/web", "/web/connexion").permitAll()
                .requestMatchers("/web/admin/**").hasRole("ADMINISTRATEUR")
                .requestMatchers("/web/enseignant/**").hasRole("ENSEIGNANT")
                .requestMatchers("/web/etudiant/**").hasRole("ETUDIANT")
                .anyRequest().authenticated())
            // Spring Security traite lui-même l'envoi (POST) du formulaire de connexion
            .formLogin(formulaire -> formulaire
                .loginPage("/web/connexion")
                .defaultSuccessUrl("/web/accueil", true)
                .failureUrl("/web/connexion?erreur"))
            .logout(deconnexion -> deconnexion
                .logoutUrl("/web/deconnexion")
                .invalidateHttpSession(true)
                .logoutSuccessUrl("/web/connexion?deconnecte"))
            .exceptionHandling(erreurs -> erreurs.accessDeniedHandler((requete, reponse, refus) -> {
                if (requete.getUserPrincipal() == null) {
                    // Formulaire envoyé après l'expiration de la session
                    reponse.sendRedirect(requete.getContextPath() + "/web/connexion?expiree");
                } else {
                    reponse.setStatus(403);
                    requete.getRequestDispatcher("/web/acces-refuse").forward(requete, reponse);
                }
            }))
            .addFilterBefore(new CompteActifFilter(authentificationService), AuthorizationFilter.class);
        // La protection CSRF reste active : th:action ajoute le jeton dans chaque formulaire
        return http.build();
    }
}
