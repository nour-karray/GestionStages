package tn.iit.gestionstages.web;

import java.time.temporal.ChronoUnit;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.dto.CompteRenduRequete;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.ReunionRequete;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Réunions de suivi côté encadrant : planification, modification, annulation et compte rendu.
 */
@Controller
@RequestMapping(EspaceEnseignantController.ADRESSE)
public class SuiviReunionController {

    private final ReunionService reunionService;
    private final StageService stageService;

    // Injection de dépendance par constructeur
    @Autowired
    public SuiviReunionController(ReunionService reunionService, StageService stageService) {
        this.reunionService = reunionService;
        this.stageService = stageService;
    }

    @GetMapping("/stages/{stageId}/reunions/nouvelle")
    public String nouvelle(@PathVariable Long stageId, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        model.addAttribute("formulaire", new ReunionRequete(null, null, null));
        return formulaire(true, stageId, compte, model);
    }

    @PostMapping("/stages/{stageId}/reunions/nouvelle")
    public String planifier(@PathVariable Long stageId, @AuthenticationPrincipal CompteUtilisateur compte,
                            @Valid @ModelAttribute("formulaire") ReunionRequete formulaire, BindingResult erreurs,
                            Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                reunionService.planifierReunion(formulaire.versEntite(), stageId, compte.getConnecte().id());
                messages.addFlashAttribute("succes", "Réunion planifiée");
                return retour(stageId);
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(true, stageId, compte, model);
    }

    @GetMapping("/reunions/{id}/modification")
    public String editer(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        Reunion r = trouver(id, compte);
        // Le champ datetime-local du navigateur est précis à la minute
        model.addAttribute("formulaire", new ReunionRequete(r.getObjet(),
                r.getDateHeure().truncatedTo(ChronoUnit.MINUTES), r.getLieu()));
        return formulaire(false, r.getStage().getId(), compte, model);
    }

    @PostMapping("/reunions/{id}/modification")
    public String modifier(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                           @Valid @ModelAttribute("formulaire") ReunionRequete formulaire, BindingResult erreurs,
                           Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        Long stageId = trouver(id, compte).getStage().getId();
        if (!erreurs.hasErrors()) {
            try {
                reunionService.modifierReunion(id, formulaire.versEntite(), compte.getConnecte().id());
                messages.addFlashAttribute("succes", "Réunion modifiée");
                return retour(stageId);
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(false, stageId, compte, model);
    }

    @PostMapping("/reunions/{id}/annulation")
    public String annuler(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                          RedirectAttributes messages) {
        Long stageId = trouver(id, compte).getStage().getId();
        return Actions.executer(() -> reunionService.annulerReunion(id, compte.getConnecte().id()), "Réunion annulée",
                SuiviStageController.ADRESSE + "/" + stageId, messages);
    }

    @GetMapping("/reunions/{id}/compte-rendu")
    public String compteRendu(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        model.addAttribute("formulaire", new CompteRenduRequete(null));
        return formulaireCompteRendu(id, compte, model);
    }

    // Le compte rendu fait passer la réunion à "Réalisée"
    @PostMapping("/reunions/{id}/compte-rendu")
    public String enregistrerCompteRendu(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                         @Valid @ModelAttribute("formulaire") CompteRenduRequete formulaire,
                                         BindingResult erreurs, Model model, RedirectAttributes messages) {
        if (!erreurs.hasErrors()) {
            try {
                Reunion realisee = reunionService.enregistrerCompteRendu(id, compte.getConnecte().id(),
                        formulaire.compteRendu());
                messages.addFlashAttribute("succes", "Compte rendu enregistré");
                return retour(realisee.getStage().getId());
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaireCompteRendu(id, compte, model);
    }

    // Refuse la réunion d'un stage que l'enseignant n'encadre pas
    private Reunion trouver(Long id, CompteUtilisateur compte) {
        return reunionService.consulterReunion(id, compte.getConnecte().id());
    }

    private String retour(Long stageId) {
        return "redirect:" + SuiviStageController.ADRESSE + "/" + stageId;
    }

    private String formulaire(boolean creation, Long stageId, CompteUtilisateur compte, Model model) {
        model.addAttribute("creation", creation);
        model.addAttribute("stage", StageDto.depuis(
                stageService.consulterStageEnseignant(stageId, compte.getConnecte().id())));
        return "web/enseignant/reunion-formulaire";
    }

    private String formulaireCompteRendu(Long id, CompteUtilisateur compte, Model model) {
        model.addAttribute("reunion", ReunionDto.depuis(trouver(id, compte)));
        return "web/enseignant/compte-rendu-formulaire";
    }
}
