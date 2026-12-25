package tn.iit.gestionstages.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.StatutEtape;

/**
 * Étape de progression renvoyée par l'API.
 */
public record EtapeDto(Long id, Long stageId, String titre, String description, LocalDate dateEcheance,
                       StatutEtape statut, LocalDateTime dateValidation, ReferenceDto validePar) {

    public static EtapeDto depuis(Etape e) {
        return new EtapeDto(e.getId(), e.getStage().getId(), e.getTitre(), e.getDescription(),
                e.getDateEcheance(), e.getStatut(), e.getDateValidation(), ReferenceDto.depuis(e.getValidePar()));
    }
}
