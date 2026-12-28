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
import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.LivrableDto;
import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.dto.ObservationDto;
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
 * Page d'un stage pour son étudiant : étapes à soumettre, avancement et livrables.
 * Les services vérifient que le stage appartient bien à l'étudiant connecté.
 */
@Controller
@RequestMapping(EspaceEtudiantController.ADRESSE)
public class MonStageController {

    private static final String ADRESSE = EspaceEtudiantController.ADRESSE + "/stages/";

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;
    private final AvancementService avancementService;

    // Injection de dépendance par constructeur
    @Autowired
    public MonStageController(StageService stageService, EtapeService etapeService, ReunionService reunionService,
                              ObservationService observationService, LivrableService livrableService,
                              AvancementService avancementService) {
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.livrableService = livrableService;
        this.avancementService = avancementService;
    }

    @GetMapping("/stages/{id}")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        Long moi = compte.getConnecte().id();
        int max = Actions.TAILLE_MAX;
        StageDto stage = trouver(id, compte);
        model.addAttribute("stage", stage);
        // L'étudiant n'agit que sur un stage en cours ; sinon la page est en lecture seule
        model.addAttribute("enCours", stage.statut() == StatutStage.EN_COURS);
        model.addAttribute("avancement", avancementService.consulterAvancementActuel(id, moi));
        model.addAttribute("etapesValidees", etapeService.calculerProgressionValidee(id, moi));
        model.addAttribute("avancements",
                Actions.tout(p -> avancementService.consulterHistoriqueAvancement(id, moi, p, max).map(AvancementDto::depuis)));
        model.addAttribute("etapes",
                Actions.tout(p -> etapeService.listerEtapesParStage(id, moi, p, max).map(EtapeDto::depuis)));
        model.addAttribute("reunions",
                Actions.tout(p -> reunionService.listerReunionsParStage(id, moi, null, p, max).map(ReunionDto::depuis)));
        model.addAttribute("observations",
                Actions.tout(p -> observationService.listerObservationsParStage(id, moi, p, max).map(ObservationDto::depuis)));
        model.addAttribute("livrables",
                Actions.tout(p -> livrableService.listerLivrablesParStage(id, moi, p, max).map(LivrableDto::depuis)));
        return "web/etudiant/stage";
    }

    // ===== Étapes =====

    @PostMapping("/etapes/{id}/debut")
    public String commencer(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                            RedirectAttributes messages) {
        Long moi = compte.getConnecte().id();
        return actionEtape(id, moi, "Étape commencée", messages, () -> etapeService.commencerEtape(id, moi));
    }

    @PostMapping("/etapes/{id}/soumission")
    public String soumettre(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                            RedirectAttributes messages) {
        Long moi = compte.getConnecte().id();
        return actionEtape(id, moi, "Étape soumise à votre encadrant", messages,
                () -> etapeService.soumettreEtape(id, moi));
    }

    private String actionEtape(Long id, Long moi, String succes, RedirectAttributes messages, Runnable action) {
        // Refuse l'étape d'un stage qui n'appartient pas à l'étudiant
        Long stageId = etapeService.consulterEtape(id, moi).getStage().getId();
        return Actions.executer(action, succes, ADRESSE + stageId, messages);
    }

    // ===== Avancement =====

    @GetMapping("/stages/{id}/avancement")
    public String nouvelAvancement(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                   Model model) {
        model.addAttribute("formulaire", new AvancementRequete(null, null));
        return formulaireAvancement(id, compte, model);
    }

    @PostMapping("/stages/{id}/avancement")
    public String declarerAvancement(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                     @Valid @ModelAttribute("formulaire") AvancementRequete formulaire,
                                     BindingResult erreurs, Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                avancementService.declarerAvancement(id, compte.getConnecte().id(), formulaire.description(),
                        formulaire.pourcentage());
                messages.addFlashAttribute("succes", "Avancement déclaré");
                return "redirect:" + ADRESSE + id;
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaireAvancement(id, compte, model);
    }

    private String formulaireAvancement(Long id, CompteUtilisateur compte, Model model) {
        model.addAttribute("stage", trouver(id, compte));
        model.addAttribute("avancement", avancementService.consulterAvancementActuel(id, compte.getConnecte().id()));
        return "web/etudiant/avancement-formulaire";
    }

    // ===== Livrables =====

    @GetMapping("/stages/{id}/livrable")
    public String nouveauLivrable(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                  Model model) {
        model.addAttribute("formulaire", new LivrableRequete(null, null, null, null));
        return formulaireLivrable(id, compte, model);
    }

    @PostMapping("/stages/{id}/livrable")
    public String deposerLivrable(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte,
                                  @Valid @ModelAttribute("formulaire") LivrableRequete formulaire,
                                  BindingResult erreurs, Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                livrableService.deposerLivrable(formulaire.versEntite(), id, compte.getConnecte().id(),
                        formulaire.etapeId());
                messages.addFlashAttribute("succes", "Livrable déposé");
                return "redirect:" + ADRESSE + id;
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaireLivrable(id, compte, model);
    }

    private String formulaireLivrable(Long id, CompteUtilisateur compte, Model model) {
        model.addAttribute("stage", trouver(id, compte));
        // Un livrable peut concerner une étape précise ou tout le stage
        model.addAttribute("etapes", Actions.tout(p -> etapeService
                .listerEtapesParStage(id, compte.getConnecte().id(), p, Actions.TAILLE_MAX).map(ReferenceDto::depuis)));
        return "web/etudiant/livrable-formulaire";
    }

    private StageDto trouver(Long id, CompteUtilisateur compte) {
        return StageDto.depuis(stageService.consulterStageEtudiant(id, compte.getConnecte().id()));
    }
}
