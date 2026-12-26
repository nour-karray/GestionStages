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

import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.EtudiantRequete;
import tn.iit.gestionstages.dto.PageDto;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.service.EtudiantService;

/**
 * API REST des étudiants, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/etudiants")
@RolesAutorises(Role.ADMINISTRATEUR)
public class EtudiantRestController {

    private final EtudiantService etudiantService;

    // Injection de dépendance par constructeur
    @Autowired
    public EtudiantRestController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    // Un seul filtre est appliqué à la fois, dans l'ordre des paramètres
    @GetMapping
    public PageDto<EtudiantDto> lister(
            @RequestParam(required = false) String mc,
            @RequestParam(required = false) String specialite,
            @RequestParam(required = false) String niveau,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int taille) {
        int limite = PageDto.limiter(taille);
        Page<Etudiant> resultat;
        if (mc != null) {
            resultat = etudiantService.rechercherEtudiants(mc, page, limite);
        } else if (specialite != null) {
            resultat = etudiantService.listerEtudiantsParSpecialite(specialite, page, limite);
        } else if (niveau != null) {
            resultat = etudiantService.listerEtudiantsParNiveau(niveau, page, limite);
        } else {
            resultat = etudiantService.listerEtudiants(page, limite);
        }
        return PageDto.depuis(resultat, EtudiantDto::depuis);
    }

    @GetMapping("/{id}")
    public EtudiantDto consulter(@PathVariable Long id) {
        return EtudiantDto.depuis(etudiantService.consulterEtudiant(id));
    }

    @PostMapping
    public ResponseEntity<EtudiantDto> ajouter(@Valid @RequestBody EtudiantRequete requete) {
        Etudiant cree = etudiantService.ajouterEtudiant(requete.versEntite());
        return ResponseEntity.created(URI.create("/api/etudiants/" + cree.getId())).body(EtudiantDto.depuis(cree));
    }

    @PutMapping("/{id}")
    public EtudiantDto modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequete requete) {
        return EtudiantDto.depuis(etudiantService.modifierEtudiant(id, requete.versEntite()));
    }

    // Désactivation : le compte est conservé avec son historique
    @PatchMapping("/{id}/desactivation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactiver(@PathVariable Long id) {
        etudiantService.desactiverEtudiant(id);
    }

    // Refusée par le service si un stage ou un historique y est lié
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        etudiantService.supprimerEtudiant(id);
    }
}
