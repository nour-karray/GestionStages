package tn.iit.gestionstages.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Données propres à l'utilisateur connecté. L'identifiant vient toujours de la session :
 * le client ne peut pas demander les données de quelqu'un d'autre.
 */
@RestController
@RequestMapping("/api/moi")
public class MonEspaceRestController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final ReunionService reunionService;
    private final ObservationService observationService;

    // Injection de dépendance par constructeur
    @Autowired
    public MonEspaceRestController(StageService stageService, EtudiantService etudiantService,
                                   ReunionService reunionService, ObservationService observationService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.reunionService = reunionService;
        this.observationService = observationService;
    }

    // Stages de l'étudiant connecté, ou stages encadrés par l'enseignant connecté
    @GetMapping("/stages")
    @RolesAutorises({Role.ENSEIGNANT, Role.ETUDIANT})
    public PageDto<StageDto> mesStages(
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        int limite = PageDto.limiter(taille);
        Long id = connecte.id();
        Page<Stage> resultat;
        if (connecte.role() == Role.ENSEIGNANT) {
            resultat = statut == null ? stageService.listerStagesParEnseignant(id, page, limite)
                    : stageService.listerStagesParEnseignantEtStatut(id, statut, page, limite);
        } else {
            resultat = statut == null ? stageService.listerStagesParEtudiant(id, page, limite)
                    : stageService.listerStagesParEtudiantEtStatut(id, statut, page, limite);
        }
        return PageDto.depuis(resultat, StageDto::depuis);
    }

    @GetMapping("/etudiants")
    @RolesAutorises(Role.ENSEIGNANT)
    public PageDto<EtudiantDto> mesEtudiants(
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        return PageDto.depuis(
                etudiantService.listerEtudiantsParEnseignant(connecte.id(), page, PageDto.limiter(taille)),
                EtudiantDto::depuis);
    }

    @GetMapping("/reunions")
    @RolesAutorises(Role.ENSEIGNANT)
    public PageDto<ReunionDto> mesReunions(
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        return PageDto.depuis(
                reunionService.listerReunionsParEnseignant(connecte.id(), page, PageDto.limiter(taille)),
                ReunionDto::depuis);
    }

    @GetMapping("/observations")
    @RolesAutorises(Role.ENSEIGNANT)
    public PageDto<ObservationDto> mesObservations(
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        return PageDto.depuis(
                observationService.listerObservationsParEnseignant(connecte.id(), page, PageDto.limiter(taille)),
                ObservationDto::depuis);
    }
}
