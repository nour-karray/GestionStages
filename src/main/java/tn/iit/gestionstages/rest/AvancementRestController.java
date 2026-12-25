package tn.iit.gestionstages.rest;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import tn.iit.gestionstages.dto.AvancementDto;
import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.securite.UtilisateurConnecte;
import tn.iit.gestionstages.service.AvancementService;

/**
 * API REST des déclarations d'avancement. L'historique est conservé : ni modification ni suppression.
 */
@RestController
@RequestMapping("/api")
public class AvancementRestController {

    private final AvancementService avancementService;

    // Injection de dépendance par constructeur
    @Autowired
    public AvancementRestController(AvancementService avancementService) {
        this.avancementService = avancementService;
    }

    @GetMapping("/stages/{stageId}/avancements")
    public PageDto<AvancementDto> lister(
            @PathVariable Long stageId,
            @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageDto.depuis(
                avancementService.consulterHistoriqueAvancement(stageId, connecte.id(), page, PageDto.limiter(taille)),
                AvancementDto::depuis);
    }

    @PostMapping("/stages/{stageId}/avancements")
    @RolesAutorises(Role.ETUDIANT)
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementDto declarer(@PathVariable Long stageId, @Valid @RequestBody AvancementRequete requete,
                              @SessionAttribute(UtilisateurConnecte.CLE_SESSION) UtilisateurConnecte connecte) {
        return AvancementDto.depuis(avancementService.declarerAvancement(
                stageId, connecte.id(), requete.description(), requete.pourcentage()));
    }
}
