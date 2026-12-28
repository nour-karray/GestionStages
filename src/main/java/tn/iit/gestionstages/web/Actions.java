package tn.iit.gestionstages.web;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;

/**
 * Outils communs aux contrôleurs web.
 */
final class Actions {

    static final int TAILLE_PAGE = 10;
    static final int TAILLE_MAX = PageDto.TAILLE_MAX;

    private Actions() {
    }

    // Exécute l'action d'un bouton puis redirige ; le message est affiché en haut de la page suivante
    static String executer(Runnable action, String succes, String retour, RedirectAttributes messages) {
        try {
            action.run();
            messages.addFlashAttribute("succes", succes);
        } catch (RegleMetierException | DonneeDupliqueeException e) {
            messages.addFlashAttribute("erreur", e.getMessage());
        } catch (OptimisticLockingFailureException e) {
            messages.addFlashAttribute("erreur", "Cette donnée vient d'être modifiée par quelqu'un d'autre : recommencez");
        }
        return "redirect:" + retour;
    }

    // Un champ de recherche vide revient à ne pas chercher
    static String motCle(String mc) {
        return mc == null || mc.isBlank() ? null : mc.trim();
    }

    // Spring ne peut pas construire le formulaire si une date ou un choix est illisible (requête écrite à la main)
    static void exigerLisible(BindingResult erreurs) {
        if (erreurs.getTarget() == null) {
            throw new RegleMetierException("Une date ou un choix du formulaire n'est pas valide");
        }
    }

    // Parcourt toutes les pages d'un service, pour remplir une liste déroulante
    static <T> List<T> tout(IntFunction<Page<T>> service) {
        List<T> resultat = new ArrayList<T>();
        Page<T> page;
        int numero = 0;
        do {
            page = service.apply(numero++);
            resultat.addAll(page.getContent());
        } while (page.hasNext());
        return resultat;
    }
}
