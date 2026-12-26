package tn.iit.gestionstages.rest;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.ObservationRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.model.Observation;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.ObservationService;

/**
 * API REST des observations et recommandations rédigées par l'encadrant.
 */
@RestController
@RequestMapping("/api")
public class ObservationRestController {

    private final ObservationService observationService;

    // Injection de dépendance par constructeur
    @Autowired
    public ObservationRestController(ObservationService observationService) {
        this.observationService = observationService;
    }

    @GetMapping("/stages/{stageId}/observations")
    public PageDto<ObservationDto> listerParStage(
            @PathVariable Long stageId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageDto.depuis(
                observationService.listerObservationsParStage(stageId, connecte.id(), page, PageDto.limiter(taille)),
                ObservationDto::depuis);
    }

    @GetMapping("/etapes/{etapeId}/observations")
    public PageDto<ObservationDto> listerParEtape(
            @PathVariable Long etapeId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageDto.depuis(
                observationService.listerObservationsParEtape(etapeId, connecte.id(), page, PageDto.limiter(taille)),
                ObservationDto::depuis);
    }

    @GetMapping("/observations/{id}")
    public ObservationDto consulter(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return ObservationDto.depuis(observationService.consulterObservation(id, connecte.id()));
    }

    @PostMapping("/stages/{stageId}/observations")
    @RolesAutorises(Role.ENSEIGNANT)
    public ResponseEntity<ObservationDto> ajouter(@PathVariable Long stageId,
                              @Valid @RequestBody ObservationRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        Observation cree = observationService.ajouterObservation(
                stageId, connecte.id(), requete.etapeId(), requete.commentaire(), requete.recommandation());
        return ResponseEntity.created(URI.create("/api/observations/" + cree.getId())).body(ObservationDto.depuis(cree));
    }
}
