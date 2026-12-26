package tn.iit.gestionstages.rest;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import tn.iit.gestionstages.dto.AffectationRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.dto.ProgressionDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.dto.StageRequete;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.StageService;

/**
 * API REST des stages. La gestion est réservée à l'administrateur ; la consultation d'un stage
 * est ouverte à son étudiant et à son encadrant.
 */
@RestController
@RequestMapping("/api/stages")
public class StageRestController {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final AvancementService avancementService;

    // Injection de dépendance par constructeur
    @Autowired
    public StageRestController(StageService stageService, EtapeService etapeService,
                               AvancementService avancementService) {
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.avancementService = avancementService;
    }

    // Un seul filtre est appliqué à la fois, dans l'ordre des paramètres.
    // Critères de recherche : voir StageService.rechercherStages
    @GetMapping
    @RolesAutorises(Role.ADMINISTRATEUR)
    public PageDto<StageDto> lister(
            @RequestParam(required = false) String mc,
            @RequestParam(defaultValue = "sujet") String critere,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(required = false) TypeStage type,
            @RequestParam(defaultValue = "false") boolean sansEncadrant,
            @RequestParam(required = false) Long entrepriseId,
            @RequestParam(required = false) Long enseignantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        int limite = PageDto.limiter(taille);
        Page<Stage> resultat;
        if (mc != null) {
            resultat = stageService.rechercherStages(critere, mc, page, limite);
        } else if (statut != null) {
            resultat = stageService.listerStagesParStatut(statut, page, limite);
        } else if (type != null) {
            resultat = stageService.listerStagesParType(type, page, limite);
        } else if (sansEncadrant) {
            resultat = stageService.listerStagesSansEncadrant(page, limite);
        } else if (entrepriseId != null) {
            resultat = stageService.listerStagesParEntreprise(entrepriseId, page, limite);
        } else if (enseignantId != null) {
            resultat = stageService.listerStagesParEnseignant(enseignantId, page, limite);
        } else {
            resultat = stageService.listerStages(page, limite);
        }
        return PageDto.depuis(resultat, StageDto::depuis);
    }

    // Le service vérifie que le stage concerne bien l'étudiant ou l'enseignant connecté
    @GetMapping("/{id}")
    public StageDto consulter(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        Stage stage = switch (connecte.role()) {
            case ADMINISTRATEUR -> stageService.consulterStage(id);
            case ENSEIGNANT -> stageService.consulterStageEnseignant(id, connecte.id());
            case ETUDIANT -> stageService.consulterStageEtudiant(id, connecte.id());
        };
        return StageDto.depuis(stage);
    }

    @GetMapping("/{id}/progression")
    public ProgressionDto consulterProgression(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return new ProgressionDto(
                avancementService.consulterAvancementActuel(id, connecte.id()),
                etapeService.calculerProgressionValidee(id, connecte.id()));
    }

    @PostMapping
    @RolesAutorises(Role.ADMINISTRATEUR)
    public ResponseEntity<StageDto> ajouter(@Valid @RequestBody StageRequete requete) {
        Stage cree = stageService.ajouterStage(requete.versEntite(), requete.etudiantId(), requete.entrepriseId());
        return ResponseEntity.created(URI.create("/api/stages/" + cree.getId())).body(StageDto.depuis(cree));
    }

    @PutMapping("/{id}")
    @RolesAutorises(Role.ADMINISTRATEUR)
    public StageDto modifier(@PathVariable Long id, @Valid @RequestBody StageRequete requete) {
        return StageDto.depuis(stageService.modifierStage(id, requete.versEntite(), requete.entrepriseId()));
    }

    // Première affectation d'un encadrant
    @PostMapping("/{id}/encadrant")
    @RolesAutorises(Role.ADMINISTRATEUR)
    public StageDto affecterEncadrant(@PathVariable Long id, @Valid @RequestBody AffectationRequete requete) {
        return StageDto.depuis(stageService.affecterEnseignant(id, requete.enseignantId()));
    }

    // Remplacement de l'encadrant actuel
    @PutMapping("/{id}/encadrant")
    @RolesAutorises(Role.ADMINISTRATEUR)
    public StageDto reaffecterEncadrant(@PathVariable Long id, @Valid @RequestBody AffectationRequete requete) {
        return StageDto.depuis(stageService.reaffecterEnseignant(id, requete.enseignantId()));
    }

    // EN_ATTENTE vers EN_COURS
    @PostMapping("/{id}/demarrage")
    @RolesAutorises(Role.ADMINISTRATEUR)
    public StageDto demarrer(@PathVariable Long id) {
        return StageDto.depuis(stageService.demarrerStage(id));
    }

    // EN_COURS vers TERMINE
    @PostMapping("/{id}/fin")
    @RolesAutorises(Role.ADMINISTRATEUR)
    public StageDto terminer(@PathVariable Long id) {
        return StageDto.depuis(stageService.terminerStage(id));
    }

    // EN_ATTENTE ou EN_COURS vers ANNULE
    @PostMapping("/{id}/annulation")
    @RolesAutorises(Role.ADMINISTRATEUR)
    public StageDto annuler(@PathVariable Long id) {
        return StageDto.depuis(stageService.annulerStage(id));
    }
}
