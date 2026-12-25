package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Stage renvoyé par l'API. "enseignant" est null tant qu'aucun encadrant n'est affecté.
 */
public record StageDto(Long id, String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
                       TypeStage typeStage, StatutStage statut, ReferenceDto etudiant,
                       ReferenceDto enseignant, ReferenceDto entreprise) {

    public static StageDto depuis(Stage s) {
        return new StageDto(s.getId(), s.getSujet(), s.getDescription(), s.getDateDebut(), s.getDateFin(),
                s.getTypeStage(), s.getStatut(), ReferenceDto.depuis(s.getEtudiant()),
                ReferenceDto.depuis(s.getEnseignant()), ReferenceDto.depuis(s.getEntreprise()));
    }
}
