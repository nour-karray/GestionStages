package tn.iit.gestionstages.dto;

/**
 * Progression d'un stage : pourcentage déclaré par l'étudiant et part des étapes validées par l'encadrant.
 */
public record ProgressionDto(int avancementDeclare, double etapesValidees) {
}
