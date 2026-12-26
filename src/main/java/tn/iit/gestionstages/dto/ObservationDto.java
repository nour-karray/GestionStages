package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.model.Observation;

/**
 * Observation renvoyée par l'API, avec son auteur réel. "etape" est null pour une observation générale.
 */
public record ObservationDto(Long id, Long stageId, ReferenceDto etape, ReferenceDto auteur, String commentaire,
                             String recommandation, LocalDateTime dateCreation) {

    public static ObservationDto depuis(Observation o) {
        return new ObservationDto(o.getId(), o.getStage().getId(), ReferenceDto.depuis(o.getEtape()),
                ReferenceDto.depuis(o.getEnseignant()), o.getCommentaire(), o.getRecommandation(),
                o.getDateCreation());
    }
}
