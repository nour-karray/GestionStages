package tn.iit.gestionstages.web;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

import tn.iit.gestionstages.dto.ReferenceDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.dto.StageRequete;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

/**
 * Pages de gestion des stages et affectation des encadrants, réservées à l'administrateur.
 */
@Controller
@RequestMapping(StageController.ADRESSE)
public class StageController {

    static final String ADRESSE = "/web/admin/stages";
    private static final String FORMULAIRE = "web/admin/stage-formulaire";

    // Critères acceptés par StageService.rechercherStages
    private static final List<String> CRITERES = List.of("sujet", "nomEtudiant", "prenomEtudiant", "matricule",
            "entreprise", "nomEnseignant", "prenomEnseignant");

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final EtapeService etapeService;
    private final AvancementService avancementService;

    // Injection de dépendance par constructeur
    @Autowired
    public StageController(StageService stageService, EtudiantService etudiantService,
                           EnseignantService enseignantService, EntrepriseService entrepriseService,
                           EtapeService etapeService, AvancementService avancementService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.etapeService = etapeService;
        this.avancementService = avancementService;
    }

    // Un seul filtre à la fois, comme dans les services
    @GetMapping
    public String lister(@RequestParam(required = false) String mc,
                         @RequestParam(defaultValue = "sujet") String critere,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(required = false) TypeStage type,
                         @RequestParam(defaultValue = "false") boolean sansEncadrant,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        String motCle = Actions.motCle(mc);
        int taille = Actions.TAILLE_PAGE;
        Page<Stage> resultat;
        if (motCle != null) {
            resultat = stageService.rechercherStages(critere, motCle, page, taille);
        } else if (statut != null) {
            resultat = stageService.listerStagesParStatut(statut, page, taille);
        } else if (type != null) {
            resultat = stageService.listerStagesParType(type, page, taille);
        } else if (sansEncadrant) {
            resultat = stageService.listerStagesSansEncadrant(page, taille);
        } else {
            resultat = stageService.listerStages(page, taille);
        }
        model.addAttribute("mc", motCle);
        model.addAttribute("critere", critere);
        model.addAttribute("criteres", CRITERES);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("type", type);
        model.addAttribute("types", TypeStage.values());
        model.addAttribute("sansEncadrant", sansEncadrant);
        model.addAttribute("page", resultat.map(StageDto::depuis));
        return "web/admin/stages";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal CompteUtilisateur compte, Model model) {
        StageDto stage = StageDto.depuis(stageService.consulterStage(id));
        model.addAttribute("stage", stage);
        model.addAttribute("avancement", avancementService.consulterAvancementActuel(id, compte.getConnecte().id()));
        model.addAttribute("etapesValidees", etapeService.calculerProgressionValidee(id, compte.getConnecte().id()));
        // Un stage terminé ou annulé n'est plus modifiable
        model.addAttribute("ouvert", stage.statut() == StatutStage.EN_ATTENTE || stage.statut() == StatutStage.EN_COURS);
        model.addAttribute("enseignants", Actions.tout(
                p -> enseignantService.listerEnseignantsActifs(p, Actions.TAILLE_MAX).map(ReferenceDto::depuis)));
        return "web/admin/stage";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new StageRequete(null, null, null, null, null, null, null));
        return formulaire(true, model);
    }

    @PostMapping
    public String ajouter(@Valid @ModelAttribute("formulaire") StageRequete formulaire, BindingResult erreurs,
                          Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        // Facultatif dans StageRequete, car l'étudiant ne change plus après la création
        if (formulaire.etudiantId() == null) {
            erreurs.rejectValue("etudiantId", "obligatoire", "est obligatoire");
        }
        if (!erreurs.hasErrors()) {
            try {
                Stage cree = stageService.ajouterStage(formulaire.versEntite(), formulaire.etudiantId(),
                        formulaire.entrepriseId());
                messages.addFlashAttribute("succes", "Stage ajouté : affectez maintenant un encadrant");
                return "redirect:" + ADRESSE + "/" + cree.getId();
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(true, model);
    }

    @GetMapping("/{id}/modification")
    public String editer(@PathVariable Long id, Model model) {
        Stage s = stageService.consulterStage(id);
        model.addAttribute("formulaire", new StageRequete(s.getSujet(), s.getDescription(), s.getDateDebut(),
                s.getDateFin(), s.getTypeStage(), s.getEtudiant().getId(), s.getEntreprise().getId()));
        return formulaire(false, model);
    }

    @PostMapping("/{id}/modification")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("formulaire") StageRequete formulaire,
                           BindingResult erreurs, Model model, RedirectAttributes messages) {
        Actions.exigerLisible(erreurs);
        if (!erreurs.hasErrors()) {
            try {
                stageService.modifierStage(id, formulaire.versEntite(), formulaire.entrepriseId());
                messages.addFlashAttribute("succes", "Stage modifié");
                return "redirect:" + ADRESSE + "/" + id;
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return formulaire(false, model);
    }

    // Première affectation, ou remplacement de l'encadrant actuel
    @PostMapping("/{id}/encadrant")
    public String affecter(@PathVariable Long id, @RequestParam(required = false) Long enseignantId,
                           RedirectAttributes messages) {
        return action(id, "Encadrant affecté", messages, () -> {
            if (stageService.consulterStage(id).getEnseignant() == null) {
                stageService.affecterEnseignant(id, enseignantId);
            } else {
                stageService.reaffecterEnseignant(id, enseignantId);
            }
        });
    }

    @PostMapping("/{id}/demarrage")
    public String demarrer(@PathVariable Long id, RedirectAttributes messages) {
        return action(id, "Stage démarré", messages, () -> stageService.demarrerStage(id));
    }

    @PostMapping("/{id}/fin")
    public String terminer(@PathVariable Long id, RedirectAttributes messages) {
        return action(id, "Stage terminé", messages, () -> stageService.terminerStage(id));
    }

    @PostMapping("/{id}/annulation")
    public String annuler(@PathVariable Long id, RedirectAttributes messages) {
        return action(id, "Stage annulé", messages, () -> stageService.annulerStage(id));
    }

    private String action(Long id, String succes, RedirectAttributes messages, Runnable action) {
        return Actions.executer(action, succes, ADRESSE + "/" + id, messages);
    }

    // Listes déroulantes du formulaire
    private String formulaire(boolean creation, Model model) {
        model.addAttribute("creation", creation);
        model.addAttribute("types", TypeStage.values());
        model.addAttribute("entreprises", Actions.tout(
                p -> entrepriseService.listerEntreprises(p, Actions.TAILLE_MAX).map(ReferenceDto::depuis)));
        if (creation) {
            model.addAttribute("etudiants", Actions.tout(p -> etudiantService.listerEtudiants(p, Actions.TAILLE_MAX))
                    .stream().filter(Etudiant::isActif).map(ReferenceDto::depuis).toList());
        }
        return FORMULAIRE;
    }
}
