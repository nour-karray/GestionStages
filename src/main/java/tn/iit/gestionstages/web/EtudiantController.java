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

import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.EtudiantRequete;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.service.EtudiantService;

/**
 * Pages de gestion des etudiants, réservées à l'administrateur (voir SecuriteWebConfig).
 */
@Controller
@RequestMapping(EtudiantController.ADRESSE)
public class EtudiantController {

    static final String ADRESSE = "/web/admin/etudiants";
    private static final String FORMULAIRE = "web/admin/etudiant-formulaire";

    private final EtudiantService etudiantService;

    // Injection de dépendance par constructeur
    @Autowired
    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String mc, @RequestParam(defaultValue = "0") int page,
                         Model model) {
        String motCle = Actions.motCle(mc);
        Page<Etudiant> resultat = motCle == null
                ? etudiantService.listerEtudiants(page, Actions.TAILLE_PAGE)
                : etudiantService.rechercherEtudiants(motCle, page, Actions.TAILLE_PAGE);
        model.addAttribute("mc", motCle);
        model.addAttribute("page", resultat.map(EtudiantDto::depuis));
        return "web/admin/etudiants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new EtudiantRequete(null, null, null, null, null, null, null, null));
        return FORMULAIRE;
    }

    // En cas d'erreur, le formulaire est réaffiché avec les valeurs saisies
    @PostMapping
    public String ajouter(@Valid @ModelAttribute("formulaire") EtudiantRequete formulaire, BindingResult erreurs,
                          RedirectAttributes messages) {
        return enregistrer(() -> etudiantService.ajouterEtudiant(formulaire.versEntite()), "Étudiant ajouté", erreurs, messages);
    }

    @GetMapping("/{id}")
    public String editer(@PathVariable Long id, Model model) {
        Etudiant e = etudiantService.consulterEtudiant(id);
        model.addAttribute("formulaire", new EtudiantRequete(e.getNom(), e.getPrenom(), e.getEmail(), null, e.getMatricule(), e.getSpecialite(), e.getNiveau(), e.getTelephone()));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("formulaire") EtudiantRequete formulaire,
                           BindingResult erreurs, RedirectAttributes messages) {
        return enregistrer(() -> etudiantService.modifierEtudiant(id, formulaire.versEntite()), "Étudiant modifié", erreurs, messages);
    }

    // Désactivation : le compte est conservé avec son historique
    @PostMapping("/{id}/desactivation")
    public String desactiver(@PathVariable Long id, RedirectAttributes messages) {
        return Actions.executer(() -> etudiantService.desactiverEtudiant(id), "Compte désactivé", ADRESSE, messages);
    }

    // Refusée par le service si un stage ou un historique y est lié
    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, RedirectAttributes messages) {
        return Actions.executer(() -> etudiantService.supprimerEtudiant(id), "Étudiant supprimé", ADRESSE, messages);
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
