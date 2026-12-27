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

import tn.iit.gestionstages.dto.AvancementDto;
import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.LivrableDto;
import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.ObservationRequete;
import tn.iit.gestionstages.dto.ReferenceDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Page de suivi d'un stage par son encadrant, et ajout d'une observation.
 * Les services vérifient que l'enseignant connecté encadre bien ce stage.
 */
@Controller
@RequestMapping(SuiviStageController.ADRESSE + "/{id}")
public class SuiviStageController {

    static final String ADRESSE = EspaceEnseignantController.ADRESSE + "/stages";
    private static final int AVANCEMENTS_AFFICHES = 5;

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;
    private final AvancementService avancementService;

    // Injection de dépendance par constructeur
    @Autowired
    public SuiviStageController(StageService stageService, EtapeService etapeService, ReunionService reunionService,
                                ObservationService observationService, LivrableService livrableService,
                                AvancementService avancementService) {
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.livrableService = livrableService;
        this.avancementService = avancementService;
    }

    @GetMapping
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        Long moi = compte.getConnecte().id();
        int max = Actions.TAILLE_MAX;
        StageDto stage = StageDto.depuis(stageService.consulterStageEnseignant(id, moi));
        model.addAttribute("stage", stage);
        // Étapes et réunions se préparent avant le démarrage ; valider et observer demandent un stage en cours
        model.addAttribute("enCours", stage.statut() == StatutStage.EN_COURS);
        model.addAttribute("ouvert", stage.statut() == StatutStage.EN_ATTENTE || stage.statut() == StatutStage.EN_COURS);
        model.addAttribute("avancement", avancementService.consulterAvancementActuel(id, moi));
        model.addAttribute("etapesValidees", etapeService.calculerProgressionValidee(id, moi));
        model.addAttribute("avancements", avancementService
                .consulterHistoriqueAvancement(id, moi, 0, AVANCEMENTS_AFFICHES).map(AvancementDto::depuis).getContent());
        model.addAttribute("etapes",
                Actions.tout(p -> etapeService.listerEtapesParStage(id, moi, p, max).map(EtapeDto::depuis)));
        model.addAttribute("reunions",
                Actions.tout(p -> reunionService.listerReunionsParStage(id, moi, null, p, max).map(ReunionDto::depuis)));
        model.addAttribute("observations",
                Actions.tout(p -> observationService.listerObservationsParStage(id, moi, p, max).map(ObservationDto::depuis)));
        model.addAttribute("livrables",
                Actions.tout(p -> livrableService.listerLivrablesParStage(id, moi, p, max).map(LivrableDto::depuis)));
        return "web/enseignant/stage";
    }

    @GetMapping("/observation")
    public String nouvelleObservation(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                      Model model) {
        model.addAttribute("formulaire", new ObservationRequete(null, null, null));
        return formulaire(id, compte, model);
    }

    @PostMapping("/observation")
    public String ajouterObservation(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                     @Valid @ModelAttribute("formulaire") ObservationRequete formulaire,
                                     BindingResult erreurs, Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                observationService.ajouterObservation(id, compte.getConnecte().id(), formulaire.etapeId(),
                        formulaire.commentaire(), formulaire.recommandation());
                messages.addFlashAttribute("succes", "Observation ajoutée");
                return "redirect:" + ADRESSE + "/" + id;
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(id, compte, model);
    }

    private String formulaire(Long id, CompteUtilisateur compte, Model model) {
        Long moi = compte.getConnecte().id();
        model.addAttribute("stage", StageDto.depuis(stageService.consulterStageEnseignant(id, moi)));
        // Une observation peut concerner une étape précise ou tout le stage
        model.addAttribute("etapes", Actions.tout(
                p -> etapeService.listerEtapesParStage(id, moi, p, Actions.TAILLE_MAX).map(ReferenceDto::depuis)));
        return "web/enseignant/observation-formulaire";
    }
}
