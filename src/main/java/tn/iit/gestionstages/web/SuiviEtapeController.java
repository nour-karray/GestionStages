package tn.iit.gestionstages.web;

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

import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.EtapeRequete;
import tn.iit.gestionstages.dto.ObservationRequete;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.StageService;

/**
 * Étapes d'un stage côté encadrant : ajout, modification, validation et demande de correction.
 */
@Controller
@RequestMapping(EspaceEnseignantController.ADRESSE)
public class SuiviEtapeController {

    private final EtapeService etapeService;
    private final StageService stageService;

    // Injection de dépendance par constructeur
    @Autowired
    public SuiviEtapeController(EtapeService etapeService, StageService stageService) {
        this.etapeService = etapeService;
        this.stageService = stageService;
    }

    @GetMapping("/stages/{stageId}/etapes/nouvelle")
    public String nouvelle(@PathVariable Long stageId, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        model.addAttribute("formulaire", new EtapeRequete(null, null, null));
        return formulaire(true, stageId, compte, model);
    }

    @PostMapping("/stages/{stageId}/etapes/nouvelle")
    public String ajouter(@PathVariable Long stageId, @AuthenticationPrincipal CompteUtilisateur compte,
                          @Valid @ModelAttribute("formulaire") EtapeRequete formulaire, BindingResult erreurs,
                          Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                etapeService.ajouterEtape(formulaire.versEntite(), stageId, compte.getConnecte().id());
                messages.addFlashAttribute("succes", "Étape ajoutée");
                return retour(stageId);
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(true, stageId, compte, model);
    }

    @GetMapping("/etapes/{id}/modification")
    public String editer(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        Etape e = trouver(id, compte);
        model.addAttribute("formulaire", new EtapeRequete(e.getTitre(), e.getDescription(), e.getDateEcheance()));
        return formulaire(false, e.getStage().getId(), compte, model);
    }

    @PostMapping("/etapes/{id}/modification")
    public String modifier(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                           @Valid @ModelAttribute("formulaire") EtapeRequete formulaire, BindingResult erreurs,
                           Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        Long stageId = trouver(id, compte).getStage().getId();
        if (!erreurs.hasErrors()) {
            try {
                etapeService.modifierEtape(id, formulaire.versEntite(), compte.getConnecte().id());
                messages.addFlashAttribute("succes", "Étape modifiée");
                return retour(stageId);
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(false, stageId, compte, model);
    }

    @PostMapping("/etapes/{id}/validation")
    public String valider(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                          RedirectAttributes messages) {
        Long stageId = trouver(id, compte).getStage().getId();
        return Actions.executer(() -> etapeService.validerEtape(id, compte.getConnecte().id()), "Étape validée",
                SuiviStageController.ADRESSE + "/" + stageId, messages);
    }

    @GetMapping("/etapes/{id}/correction")
    public String correction(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        model.addAttribute("formulaire", new ObservationRequete(null, null, null));
        return formulaireCorrection(id, compte, model);
    }

    // L'étape passe "À corriger" et le commentaire devient une observation visible par l'étudiant
    @PostMapping("/etapes/{id}/correction")
    public String demanderCorrection(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                     @Valid @ModelAttribute("formulaire") ObservationRequete formulaire,
                                     BindingResult erreurs, Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                Etape corrigee = etapeService.demanderCorrection(id, compte.getConnecte().id(),
                        formulaire.commentaire(), formulaire.recommandation());
                messages.addFlashAttribute("succes", "Correction demandée à l'étudiant");
                return retour(corrigee.getStage().getId());
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaireCorrection(id, compte, model);
    }

    // Refuse l'étape d'un stage que l'enseignant n'encadre pas
    private Etape trouver(Long id, CompteUtilisateur compte) {
        return etapeService.consulterEtape(id, compte.getConnecte().id());
    }

    private String retour(Long stageId) {
        return "redirect:" + SuiviStageController.ADRESSE + "/" + stageId;
    }

    private String formulaire(boolean creation, Long stageId, CompteUtilisateur compte, Model model) {
        model.addAttribute("creation", creation);
        model.addAttribute("stage", StageDto.depuis(
                stageService.consulterStageEnseignant(stageId, compte.getConnecte().id())));
        return "web/enseignant/etape-formulaire";
    }

    private String formulaireCorrection(Long id, CompteUtilisateur compte, Model model) {
        Etape etape = trouver(id, compte);
        model.addAttribute("etape", EtapeDto.depuis(etape));
        model.addAttribute("stage", StageDto.depuis(etape.getStage()));
        return "web/enseignant/correction-formulaire";
    }
}
