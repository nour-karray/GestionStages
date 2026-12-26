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

import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.EtapeRequete;
import tn.iit.gestionstages.dto.ObservationRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.EtapeService;

/**
 * API REST des étapes de progression : l'encadrant les définit et les valide,
 * l'étudiant les commence et les soumet.
 */
@RestController
@RequestMapping("/api")
public class EtapeRestController {

    private final EtapeService etapeService;

    // Injection de dépendance par constructeur
    @Autowired
    public EtapeRestController(EtapeService etapeService) {
        this.etapeService = etapeService;
    }

    @GetMapping("/stages/{stageId}/etapes")
    public PageDto<EtapeDto> lister(
            @PathVariable Long stageId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(required = false) StatutEtape statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        int limite = PageDto.limiter(taille);
        Page<Etape> resultat = statut == null
                ? etapeService.listerEtapesParStage(stageId, connecte.id(), page, limite)
                : etapeService.listerEtapesParStatut(stageId, connecte.id(), statut, page, limite);
        return PageDto.depuis(resultat, EtapeDto::depuis);
    }

    @GetMapping("/etapes/{id}")
    public EtapeDto consulter(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return EtapeDto.depuis(etapeService.consulterEtape(id, connecte.id()));
    }

    @PostMapping("/stages/{stageId}/etapes")
    @RolesAutorises(Role.ENSEIGNANT)
    public ResponseEntity<EtapeDto> ajouter(@PathVariable Long stageId, @Valid @RequestBody EtapeRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        Etape creee = etapeService.ajouterEtape(requete.versEntite(), stageId, connecte.id());
        return ResponseEntity.created(URI.create("/api/etapes/" + creee.getId())).body(EtapeDto.depuis(creee));
    }

    @PutMapping("/etapes/{id}")
    @RolesAutorises(Role.ENSEIGNANT)
    public EtapeDto modifier(@PathVariable Long id, @Valid @RequestBody EtapeRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return EtapeDto.depuis(etapeService.modifierEtape(id, requete.versEntite(), connecte.id()));
    }

    // A_FAIRE ou A_CORRIGER vers EN_COURS
    @PostMapping("/etapes/{id}/debut")
    @RolesAutorises(Role.ETUDIANT)
    public EtapeDto commencer(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return EtapeDto.depuis(etapeService.commencerEtape(id, connecte.id()));
    }

    // EN_COURS vers EN_ATTENTE
    @PostMapping("/etapes/{id}/soumission")
    @RolesAutorises(Role.ETUDIANT)
    public EtapeDto soumettre(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return EtapeDto.depuis(etapeService.soumettreEtape(id, connecte.id()));
    }

    // EN_ATTENTE vers VALIDEE
    @PostMapping("/etapes/{id}/validation")
    @RolesAutorises(Role.ENSEIGNANT)
    public EtapeDto valider(@PathVariable Long id,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return EtapeDto.depuis(etapeService.validerEtape(id, connecte.id()));
    }

    // EN_ATTENTE vers A_CORRIGER ; le commentaire devient une observation liée à l'étape
    @PostMapping("/etapes/{id}/correction")
    @RolesAutorises(Role.ENSEIGNANT)
    public EtapeDto demanderCorrection(@PathVariable Long id, @Valid @RequestBody ObservationRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return EtapeDto.depuis(etapeService.demanderCorrection(
                id, connecte.id(), requete.commentaire(), requete.recommandation()));
    }
}
