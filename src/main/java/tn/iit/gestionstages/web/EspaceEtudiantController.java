package tn.iit.gestionstages.web;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Accueil et liste des stages de l'étudiant connecté. Son identifiant vient toujours de la session,
 * il ne peut donc pas demander les stages d'un autre étudiant.
 */
@Controller
@RequestMapping(EspaceEtudiantController.ADRESSE)
public class EspaceEtudiantController {

    static final String ADRESSE = "/web/etudiant";

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final AvancementService avancementService;

    // Injection de dépendance par constructeur
    @Autowired
    public EspaceEtudiantController(StageService stageService, EtapeService etapeService,
                                    ReunionService reunionService, AvancementService avancementService) {
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.reunionService = reunionService;
        this.avancementService = avancementService;
    }

    // Les stages en cours, avec ce qu'il reste à faire
    @GetMapping
    public String accueil(@AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        Long moi = compte.getConnecte().id();
        model.addAttribute("resumes", Actions.tout(p -> stageService
                        .listerStagesParEtudiantEtStatut(moi, StatutStage.EN_COURS, p, Actions.TAILLE_MAX)
                        .map(StageDto::depuis))
                .stream().map(s -> resumer(s, moi)).toList());
        return "web/etudiant/accueil";
    }

    @GetMapping("/stages")
    public String stages(@AuthenticationPrincipal CompteUtilisateur compte,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", stageService.listerStagesParEtudiant(compte.getConnecte().id(), page,
                Actions.TAILLE_PAGE).map(StageDto::depuis));
        return "web/etudiant/stages";
    }

    private Resume resumer(StageDto stage, Long moi) {
        LocalDateTime maintenant = LocalDateTime.now();
        // Une étape en attente dépend de l'encadrant, une étape validée est finie
        List<EtapeDto> aFaire = Actions.tout(
                        p -> etapeService.listerEtapesParStage(stage.id(), moi, p, Actions.TAILLE_MAX)).stream()
                .filter(e -> switch (e.getStatut()) {
                    case A_FAIRE, EN_COURS, A_CORRIGER -> true;
                    case EN_ATTENTE, VALIDEE -> false;
                })
                .map(EtapeDto::depuis).toList();
        List<ReunionDto> reunions = Actions.tout(p -> reunionService
                        .listerReunionsParStage(stage.id(), moi, StatutReunion.PLANIFIEE, p, Actions.TAILLE_MAX)).stream()
                .filter(r -> r.getDateHeure().isAfter(maintenant))
                .map(ReunionDto::depuis).toList();
        return new Resume(stage, avancementService.consulterAvancementActuel(stage.id(), moi),
                etapeService.calculerProgressionValidee(stage.id(), moi), aFaire, reunions);
    }

    // Résumé d'un stage en cours, affiché sur l'accueil
    public record Resume(StageDto stage, int avancement, double etapesValidees, List<EtapeDto> aFaire,
                         List<ReunionDto> reunions) {
    }
}
