package tn.iit.gestionstages.web;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.dto.EnseignantDto;
import tn.iit.gestionstages.dto.EnseignantRequete;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.service.EnseignantService;

/**
 * Pages de gestion des enseignants, réservées à l'administrateur (voir SecuriteWebConfig).
 */
@Controller
@RequestMapping(EnseignantController.ADRESSE)
public class EnseignantController {

    static final String ADRESSE = "/web/admin/enseignants";
    private static final String FORMULAIRE = "web/admin/enseignant-formulaire";

    private final EnseignantService enseignantService;

    // Injection de dépendance par constructeur
    @Autowired
    public EnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String mc, @RequestParam(defaultValue = "0") int page,
                         Model model) {
        String motCle = Actions.motCle(mc);
        Page<Enseignant> resultat = motCle == null
                ? enseignantService.listerEnseignants(page, Actions.TAILLE_PAGE)
                : enseignantService.rechercherEnseignants(motCle, page, Actions.TAILLE_PAGE);
        model.addAttribute("mc", motCle);
        model.addAttribute("page", resultat.map(EnseignantDto::depuis));
        return "web/admin/enseignants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new EnseignantRequete(null, null, null, null, null, null, null));
        return FORMULAIRE;
    }

    // En cas d'erreur, le formulaire est réaffiché avec les valeurs saisies
    @PostMapping
    public String ajouter(@Valid @ModelAttribute("formulaire") EnseignantRequete formulaire, BindingResult erreurs,
                          RedirectAttributes messages) {
        return enregistrer(() -> enseignantService.ajouterEnseignant(formulaire.versEntite()), "Enseignant ajouté", erreurs, messages);
    }

    @GetMapping("/{id}")
    public String editer(@PathVariable Long id, Model model) {
        Enseignant e = enseignantService.consulterEnseignant(id);
        model.addAttribute("formulaire", new EnseignantRequete(e.getNom(), e.getPrenom(), e.getEmail(), null, e.getGrade(), e.getDepartement(), e.getTelephone()));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("formulaire") EnseignantRequete formulaire,
                           BindingResult erreurs, RedirectAttributes messages) {
        return enregistrer(() -> enseignantService.modifierEnseignant(id, formulaire.versEntite()), "Enseignant modifié", erreurs, messages);
    }

    // Désactivation : le compte est conservé avec son historique
    @PostMapping("/{id}/desactivation")
    public String desactiver(@PathVariable Long id, RedirectAttributes messages) {
        return Actions.executer(() -> enseignantService.desactiverEnseignant(id), "Compte désactivé", ADRESSE, messages);
    }

    // Refusée par le service si un stage ou un historique y est lié
    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, RedirectAttributes messages) {
        return Actions.executer(() -> enseignantService.supprimerEnseignant(id), "Enseignant supprimé", ADRESSE, messages);
    }

    private String enregistrer(Runnable action, String succes, BindingResult erreurs, RedirectAttributes messages) {
        if (erreurs.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            action.run();
        } catch (RegleMetierException | DonneeDupliqueeException e) {
            // Erreur générale du formulaire, par exemple un email déjà utilisé
            erreurs.reject("metier", e.getMessage());
            return FORMULAIRE;
        }
        messages.addFlashAttribute("succes", succes);
        return "redirect:" + ADRESSE;
    }
}
