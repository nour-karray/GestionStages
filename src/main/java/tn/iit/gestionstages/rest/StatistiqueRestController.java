package tn.iit.gestionstages.rest;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.securite.Role;
import tn.iit.gestionstages.securite.RolesAutorises;
import tn.iit.gestionstages.service.StatistiqueService;

/**
 * API REST des statistiques du tableau de bord, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/statistiques")
@RolesAutorises(Role.ADMINISTRATEUR)
public class StatistiqueRestController {

    private final StatistiqueService statistiqueService;

    // Injection de dépendance par constructeur
    @Autowired
    public StatistiqueRestController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping
    public StatistiquesDto consulter() {
        Map<StatutStage, Long> parStatut = new EnumMap<StatutStage, Long>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, statistiqueService.compterStagesParStatut(statut));
        }
        Map<TypeStage, Long> parType = new EnumMap<TypeStage, Long>(TypeStage.class);
        for (TypeStage type : TypeStage.values()) {
            parType.put(type, statistiqueService.compterStagesParType(type));
        }
        return new StatistiquesDto(
                statistiqueService.compterEtudiants(),
                statistiqueService.compterEnseignants(),
                statistiqueService.compterEntreprises(),
                statistiqueService.compterStages(),
                statistiqueService.compterStagesSansEncadrant(),
                parStatut,
                parType);
    }
}
