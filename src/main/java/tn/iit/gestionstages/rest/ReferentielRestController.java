package tn.iit.gestionstages.rest;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.OptionDto;
import tn.iit.gestionstages.dto.ReferentielDto;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.securite.Role;

/**
 * API REST des listes de valeurs (statuts, types, rôles). Les codes viennent des énumérations
 * et les libellés du fichier messages.properties.
 */
@RestController
@RequestMapping("/api/referentiels")
public class ReferentielRestController {

    // Critères acceptés par StageService.rechercherStages
    private static final List<String> CRITERES = List.of("sujet", "nomEtudiant", "prenomEtudiant", "matricule",
            "entreprise", "nomEnseignant", "prenomEnseignant");

    private final MessageSource messages;

    // Injection de dépendance par constructeur
    @Autowired
    public ReferentielRestController(MessageSource messages) {
        this.messages = messages;
    }

    @GetMapping
    public ReferentielDto consulter() {
        return new ReferentielDto(
                options(Role.values()),
                options(StatutStage.values()),
                options(TypeStage.values()),
                options(StatutEtape.values()),
                options(StatutReunion.values()),
                CRITERES.stream().map(critere -> option("CritereRecherche", critere)).toList());
    }

    private List<OptionDto> options(Enum<?>[] valeurs) {
        return Stream.of(valeurs)
                .map(valeur -> option(valeur.getDeclaringClass().getSimpleName(), valeur.name()))
                .toList();
    }

    private OptionDto option(String famille, String code) {
        return new OptionDto(code, messages.getMessage(famille + "." + code, null, LocaleContextHolder.getLocale()));
    }
}
