package tn.iit.gestionstages.web;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.service.StatistiqueService;

/**
 * Accueil de l'administrateur : statistiques des stages.
 */
@Controller
public class TableauDeBordController {

    private final StatistiqueService statistiqueService;

    // Injection de dépendance par constructeur
    @Autowired
    public TableauDeBordController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping("/web/admin")
    public String consulter(Model model) {
        Map<StatutStage, Long> parStatut = new EnumMap<StatutStage, Long>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, statistiqueService.compterStagesParStatut(statut));
        }
        Map<TypeStage, Long> parType = new EnumMap<TypeStage, Long>(TypeStage.class);
        for (TypeStage type : TypeStage.values()) {
            parType.put(type, statistiqueService.compterStagesParType(type));
        }
        model.addAttribute("stats", new StatistiquesDto(
                statistiqueService.compterEtudiants(),
                statistiqueService.compterEnseignants(),
                statistiqueService.compterEntreprises(),
                statistiqueService.compterStages(),
                statistiqueService.compterStagesSansEncadrant(),
                parStatut,
                parType));
        return "web/admin/tableau-de-bord";
    }
}
