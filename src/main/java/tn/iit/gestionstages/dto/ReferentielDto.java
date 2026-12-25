package tn.iit.gestionstages.dto;

import java.util.List;

/**
 * Listes de valeurs nécessaires à l'interface. Elles viennent des énumérations Java :
 * une valeur ajoutée côté serveur apparaît dans l'interface sans la modifier.
 */
public record ReferentielDto(List<OptionDto> roles, List<OptionDto> statutsStage, List<OptionDto> typesStage,
                             List<OptionDto> statutsEtape, List<OptionDto> statutsReunion,
                             List<OptionDto> criteresRecherche) {
}
