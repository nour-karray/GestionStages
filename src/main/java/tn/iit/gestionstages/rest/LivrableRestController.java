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

import tn.iit.gestionstages.dto.LivrableDto;
import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.model.Livrable;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.LivrableService;

/**
 * API REST des livrables (description ou lien) déposés par l'étudiant.
 */
@RestController
@RequestMapping("/api")
public class LivrableRestController {

    private final LivrableService livrableService;

    // Injection de dépendance par constructeur
    @Autowired
    public LivrableRestController(LivrableService livrableService) {
        this.livrableService = livrableService;
    }

    @GetMapping("/stages/{stageId}/livrables")
    public PageDto<LivrableDto> listerParStage(
            @PathVariable Long stageId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageDto.depuis(
                livrableService.listerLivrablesParStage(stageId, connecte.id(), page, PageDto.limiter(taille)),
                LivrableDto::depuis);
    }

    @GetMapping("/etapes/{etapeId}/livrables")
    public PageDto<LivrableDto> listerParEtape(
            @PathVariable Long etapeId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageDto.depuis(
                livrableService.listerLivrablesParEtape(etapeId, connecte.id(), page, PageDto.limiter(taille)),
                LivrableDto::depuis);
    }

    @GetMapping("/livrables/{id}")
    public LivrableDto consulter(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return LivrableDto.depuis(livrableService.consulterLivrable(id, connecte.id()));
    }

    @PostMapping("/stages/{stageId}/livrables")
    @RolesAutorises(Role.ETUDIANT)
    public ResponseEntity<LivrableDto> deposer(@PathVariable Long stageId,
                              @Valid @RequestBody LivrableRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        Livrable cree = livrableService.deposerLivrable(
                requete.versEntite(), stageId, connecte.id(), requete.etapeId());
        return ResponseEntity.created(URI.create("/api/livrables/" + cree.getId())).body(LivrableDto.depuis(cree));
    }
}
