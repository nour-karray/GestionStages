package tn.iit.gestionstages.rest;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.EnseignantDto;
import tn.iit.gestionstages.dto.EnseignantRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.service.EnseignantService;

/**
 * API REST des enseignants, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/enseignants")
@RolesAutorises(Role.ADMINISTRATEUR)
public class EnseignantRestController {

    private final EnseignantService enseignantService;

    // Injection de dépendance par constructeur
    @Autowired
    public EnseignantRestController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    // Un seul filtre est appliqué à la fois, dans l'ordre des paramètres
    @GetMapping
    public PageDto<EnseignantDto> lister(
            @RequestParam(required = false) String mc,
            @RequestParam(required = false) String departement,
            @RequestParam(defaultValue = "false") boolean actifs,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        int limite = PageDto.limiter(taille);
        Page<Enseignant> resultat;
        if (mc != null) {
            resultat = enseignantService.rechercherEnseignants(mc, page, limite);
        } else if (departement != null) {
            resultat = enseignantService.listerEnseignantsParDepartement(departement, page, limite);
        } else if (actifs) {
            resultat = enseignantService.listerEnseignantsActifs(page, limite);
        } else {
            resultat = enseignantService.listerEnseignants(page, limite);
        }
        return PageDto.depuis(resultat, EnseignantDto::depuis);
    }

    @GetMapping("/{id}")
    public EnseignantDto consulter(@PathVariable Long id) {
        return EnseignantDto.depuis(enseignantService.consulterEnseignant(id));
    }

    @PostMapping
    public ResponseEntity<EnseignantDto> ajouter(@Valid @RequestBody EnseignantRequete requete) {
        Enseignant cree = enseignantService.ajouterEnseignant(requete.versEntite());
        return ResponseEntity.created(URI.create("/api/enseignants/" + cree.getId())).body(EnseignantDto.depuis(cree));
    }

    @PutMapping("/{id}")
    public EnseignantDto modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequete requete) {
        return EnseignantDto.depuis(enseignantService.modifierEnseignant(id, requete.versEntite()));
    }

    // Désactivation : le compte est conservé avec son historique
    @PatchMapping("/{id}/desactivation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactiver(@PathVariable Long id) {
        enseignantService.desactiverEnseignant(id);
    }

    // Refusée par le service si un stage ou un historique y est lié
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        enseignantService.supprimerEnseignant(id);
    }
}
