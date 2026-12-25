package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.model.Livrable;

/**
 * Livrable renvoyé par l'API. "etape" est null pour un livrable général au stage.
 */
public record LivrableDto(Long id, Long stageId, ReferenceDto etape, String titre, String description,
                          String lien, LocalDateTime dateDepot) {

    public static LivrableDto depuis(Livrable l) {
        return new LivrableDto(l.getId(), l.getStage().getId(), ReferenceDto.depuis(l.getEtape()), l.getTitre(),
                l.getDescription(), l.getLien(), l.getDateDepot());
    }
}
