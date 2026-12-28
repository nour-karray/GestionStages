package tn.iit.gestionstages.web;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Accueil et listes de l'enseignant connecté. Son identifiant vient toujours de la session,
 * il ne peut donc pas demander les données d'un autre enseignant.
 */
@Controller
@RequestMapping(EspaceEnseignantController.ADRESSE)
public class EspaceEnseignantController {

    static final String ADRESSE = "/web/enseignant";
    private static final int REUNIONS_ACCUEIL = 5;

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;

    // Injection de dépendance par constructeur
    @Autowired
    public EspaceEnseignantController(StageService stageService, EtudiantService etudiantService,
                                      EtapeService etapeService, ReunionService reunionService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.etapeService = etapeService;
        this.reunionService = reunionService;
    }

    // Ce qui attend l'enseignant : étapes à valider et prochaines réunions
    @GetMapping
    public String accueil(@AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        Long moi = compte.getConnecte().id();
        List<StageDto> enCours = Actions.tout(p -> stageService
                .listerStagesParEnseignantEtStatut(moi, StatutStage.EN_COURS, p, Actions.TAILLE_MAX).map(StageDto::depuis));
        List<EtapeAValider> aValider = enCours.stream()
                .flatMap(s -> Actions.tout(p -> etapeService
                                .listerEtapesParStatut(s.id(), moi, StatutEtape.EN_ATTENTE, p, Actions.TAILLE_MAX))
                        .stream().map(e -> new EtapeAValider(s, EtapeDto.depuis(e))))
                .toList();
        LocalDateTime maintenant = LocalDateTime.now();
        model.addAttribute("etudiants", etudiantService.listerEtudiantsParEnseignant(moi, 0, 1).getTotalElements());
        model.addAttribute("stagesEnCours", enCours.size());
        model.addAttribute("aValider", aValider);
        model.addAttribute("reunions", Actions.tout(
                        p -> reunionService.listerReunionsParEnseignant(moi, p, Actions.TAILLE_MAX)).stream()
                .filter(r -> r.getStatut() == StatutReunion.PLANIFIEE && r.getDateHeure().isAfter(maintenant))
                .limit(REUNIONS_ACCUEIL).map(ReunionDto::depuis).toList());
        return "web/enseignant/accueil";
    }

    @GetMapping("/etudiants")
    public String etudiants(@AuthenticationPrincipal CompteUtilisateur compte,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", etudiantService.listerEtudiantsParEnseignant(compte.getConnecte().id(), page,
                Actions.TAILLE_PAGE).map(EtudiantDto::depuis));
        return "web/enseignant/etudiants";
    }

    @GetMapping("/stages")
    public String stages(@AuthenticationPrincipal CompteUtilisateur compte,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        Long moi = compte.getConnecte().id();
        Page<Stage> resultat = statut == null
                ? stageService.listerStagesParEnseignant(moi, page, Actions.TAILLE_PAGE)
                : stageService.listerStagesParEnseignantEtStatut(moi, statut, page, Actions.TAILLE_PAGE);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("page", resultat.map(StageDto::depuis));
        return "web/enseignant/stages";
    }

    @GetMapping("/reunions")
    public String reunions(@AuthenticationPrincipal CompteUtilisateur compte,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", reunionService.listerReunionsParEnseignant(compte.getConnecte().id(), page,
                Actions.TAILLE_PAGE).map(ReunionDto::depuis));
        return "web/enseignant/reunions";
    }

    // Étape soumise, avec le stage auquel elle appartient
    public record EtapeAValider(StageDto stage, EtapeDto etape) {
    }
}
