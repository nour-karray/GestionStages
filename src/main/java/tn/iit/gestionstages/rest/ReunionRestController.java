package tn.iit.gestionstages.rest;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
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

import tn.iit.gestionstages.dto.CompteRenduRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.ReunionRequete;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.ReunionService;

/**
 * API REST des réunions de suivi, gérées par l'encadrant du stage.
 */
@RestController
@RequestMapping("/api")
public class ReunionRestController {

    private final ReunionService reunionService;

    // Injection de dépendance par constructeur
    @Autowired
    public ReunionRestController(ReunionService reunionService) {
        this.reunionService = reunionService;
    }

    @GetMapping("/stages/{stageId}/reunions")
    public PageDto<ReunionDto> lister(
            @PathVariable Long stageId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(required = false) StatutReunion statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageDto.depuis(
                reunionService.listerReunionsParStage(stageId, connecte.id(), statut, page, PageDto.limiter(taille)),
                ReunionDto::depuis);
    }

    @GetMapping("/reunions/{id}")
    public ReunionDto consulter(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return ReunionDto.depuis(reunionService.consulterReunion(id, connecte.id()));
    }

    @PostMapping("/stages/{stageId}/reunions")
    @RolesAutorises(Role.ENSEIGNANT)
    public ResponseEntity<ReunionDto> planifier(@PathVariable Long stageId, @Valid @RequestBody ReunionRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        Reunion creee = reunionService.planifierReunion(requete.versEntite(), stageId, connecte.id());
        return ResponseEntity.created(URI.create("/api/reunions/" + creee.getId())).body(ReunionDto.depuis(creee));
    }

    @PutMapping("/reunions/{id}")
    @RolesAutorises(Role.ENSEIGNANT)
    public ReunionDto modifier(@PathVariable Long id, @Valid @RequestBody ReunionRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return ReunionDto.depuis(reunionService.modifierReunion(id, requete.versEntite(), connecte.id()));
    }

    // PLANIFIEE vers ANNULEE : la réunion reste dans l'historique
    @PostMapping("/reunions/{id}/annulation")
    @RolesAutorises(Role.ENSEIGNANT)
    public ReunionDto annuler(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return ReunionDto.depuis(reunionService.annulerReunion(id, connecte.id()));
    }

    // PLANIFIEE vers REALISEE
    @PostMapping("/reunions/{id}/compte-rendu")
    @RolesAutorises(Role.ENSEIGNANT)
    public ReunionDto enregistrerCompteRendu(@PathVariable Long id, @Valid @RequestBody CompteRenduRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return ReunionDto.depuis(
                reunionService.enregistrerCompteRendu(id, connecte.id(), requete.compteRendu()));
    }
}
