package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Etudiant;

/**
 * Résumé d'une entité liée (identifiant et libellé). Évite d'imbriquer des objets complets
 * et les boucles JSON entre entités bidirectionnelles.
 */
public record ReferenceDto(Long id, String libelle) {

    public static ReferenceDto depuis(Etudiant etudiant) {
        return new ReferenceDto(etudiant.getId(), etudiant.getPrenom() + " " + etudiant.getNom());
    }

    public static ReferenceDto depuis(Enseignant enseignant) {
        return enseignant == null ? null
                : new ReferenceDto(enseignant.getId(), enseignant.getPrenom() + " " + enseignant.getNom());
    }

    public static ReferenceDto depuis(Entreprise entreprise) {
        return new ReferenceDto(entreprise.getId(), entreprise.getRaisonSociale());
    }

    public static ReferenceDto depuis(Etape etape) {
        return etape == null ? null : new ReferenceDto(etape.getId(), etape.getTitre());
    }
}
