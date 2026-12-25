package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.StatutReunion;

/**
 * Réunion de suivi renvoyée par l'API. Le sujet du stage et l'étudiant servent à l'agenda de l'enseignant.
 */
public record ReunionDto(Long id, Long stageId, String sujetStage, ReferenceDto etudiant, String objet,
                         LocalDateTime dateHeure, String lieu, String compteRendu, StatutReunion statut) {

    public static ReunionDto depuis(Reunion r) {
        return new ReunionDto(r.getId(), r.getStage().getId(), r.getStage().getSujet(),
                ReferenceDto.depuis(r.getStage().getEtudiant()), r.getObjet(), r.getDateHeure(),
                r.getLieu(), r.getCompteRendu(), r.getStatut());
    }
}
