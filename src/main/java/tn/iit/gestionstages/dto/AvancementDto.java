package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.model.Avancement;

/**
 * Déclaration d'avancement renvoyée par l'API.
 */
public record AvancementDto(Long id, Long stageId, String description, int pourcentage,
                            LocalDateTime dateDeclaration) {

    public static AvancementDto depuis(Avancement a) {
        return new AvancementDto(a.getId(), a.getStage().getId(), a.getDescription(), a.getPourcentage(),
                a.getDateDeclaration());
    }
}
