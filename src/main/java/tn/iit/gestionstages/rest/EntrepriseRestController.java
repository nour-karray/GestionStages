package tn.iit.gestionstages.rest;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.EntrepriseDto;
import tn.iit.gestionstages.dto.EntrepriseRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.service.EntrepriseService;

/**
 * API REST des entreprises d'accueil, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/entreprises")
@RolesAutorises(Role.ADMINISTRATEUR)
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;

    // Injection de dépendance par constructeur
    @Autowired
    public EntrepriseRestController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    // Un seul filtre est appliqué à la fois, dans l'ordre des paramètres
    @GetMapping
    public PageDto<EntrepriseDto> lister(
            @RequestParam(required = false) String mc,
            @RequestParam(required = false) String secteur,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        int limite = PageDto.limiter(taille);
        Page<Entreprise> resultat;
        if (mc != null) {
            resultat = entrepriseService.rechercherEntreprises(mc, page, limite);
        } else if (secteur != null) {
            resultat = entrepriseService.listerEntreprisesParSecteurActivite(secteur, page, limite);
        } else {
            resultat = entrepriseService.listerEntreprises(page, limite);
        }
        return PageDto.depuis(resultat, EntrepriseDto::depuis);
    }

    @GetMapping("/{id}")
    public EntrepriseDto consulter(@PathVariable Long id) {
        return EntrepriseDto.depuis(entrepriseService.consulterEntreprise(id));
    }

    @PostMapping
    public ResponseEntity<EntrepriseDto> ajouter(@Valid @RequestBody EntrepriseRequete requete) {
        Entreprise cree = entrepriseService.ajouterEntreprise(requete.versEntite());
        return ResponseEntity.created(URI.create("/api/entreprises/" + cree.getId())).body(EntrepriseDto.depuis(cree));
    }

    @PutMapping("/{id}")
    public EntrepriseDto modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequete requete) {
        return EntrepriseDto.depuis(entrepriseService.modifierEntreprise(id, requete.versEntite()));
    }

    // Refusée par le service si un stage ou un historique y est lié
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        entrepriseService.supprimerEntreprise(id);
    }
}
