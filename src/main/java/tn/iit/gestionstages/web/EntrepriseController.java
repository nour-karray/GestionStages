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

import tn.iit.gestionstages.dto.EntrepriseDto;
import tn.iit.gestionstages.dto.EntrepriseRequete;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.service.EntrepriseService;

/**
 * Pages de gestion des entreprises, réservées à l'administrateur (voir SecuriteWebConfig).
 */
@Controller
@RequestMapping(EntrepriseController.ADRESSE)
public class EntrepriseController {

    static final String ADRESSE = "/web/admin/entreprises";
    private static final String FORMULAIRE = "web/admin/entreprise-formulaire";

    private final EntrepriseService entrepriseService;

    // Injection de dépendance par constructeur
    @Autowired
    public EntrepriseController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String mc, @RequestParam(defaultValue = "0") int page,
                         Model model) {
        String motCle = Actions.motCle(mc);
        Page<Entreprise> resultat = motCle == null
                ? entrepriseService.listerEntreprises(page, Actions.TAILLE_PAGE)
                : entrepriseService.rechercherEntreprises(motCle, page, Actions.TAILLE_PAGE);
        model.addAttribute("mc", motCle);
        model.addAttribute("page", resultat.map(EntrepriseDto::depuis));
        return "web/admin/entreprises";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("formulaire", new EntrepriseRequete(null, null, null, null, null));
        return FORMULAIRE;
    }

    // En cas d'erreur, le formulaire est réaffiché avec les valeurs saisies
    @PostMapping
    public String ajouter(@Valid @ModelAttribute("formulaire") EntrepriseRequete formulaire, BindingResult erreurs,
                          RedirectAttributes messages) {
        return enregistrer(() -> entrepriseService.ajouterEntreprise(formulaire.versEntite()), "Entreprise ajoutée", erreurs, messages);
    }

    @GetMapping("/{id}")
    public String editer(@PathVariable Long id, Model model) {
        Entreprise e = entrepriseService.consulterEntreprise(id);
        model.addAttribute("formulaire", new EntrepriseRequete(e.getRaisonSociale(), e.getAdresse(), e.getEmail(), e.getTelephone(), e.getSecteurActivite()));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("formulaire") EntrepriseRequete formulaire,
                           BindingResult erreurs, RedirectAttributes messages) {
        return enregistrer(() -> entrepriseService.modifierEntreprise(id, formulaire.versEntite()), "Entreprise modifiée", erreurs, messages);
    }

    // Refusée par le service si un stage ou un historique y est lié
    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, RedirectAttributes messages) {
        return Actions.executer(() -> entrepriseService.supprimerEntreprise(id), "Entreprise supprimée", ADRESSE, messages);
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
