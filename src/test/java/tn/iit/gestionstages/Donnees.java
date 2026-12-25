package tn.iit.gestionstages;

import java.time.LocalDate;

import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;

/**
 * Données de test communes aux tests unitaires (objets en mémoire, sans base).
 */
final class Donnees {

    static final LocalDate DEBUT = LocalDate.of(2027, 1, 1);
    static final LocalDate FIN = LocalDate.of(2027, 6, 30);

    private Donnees() {
    }

    static Etudiant etudiant(Long id) {
        Etudiant etudiant = new Etudiant("Ben Ali", "Sami", "sami@iit.tn", "secret123",
                "M001", "Informatique", "3A", null);
        etudiant.setId(id);
        return etudiant;
    }

    static Enseignant enseignant(Long id) {
        Enseignant enseignant = new Enseignant("Trabelsi", "Ahmed", "ahmed@iit.tn", "secret123",
                "Maitre assistant", "Informatique", null);
        enseignant.setId(id);
        return enseignant;
    }

    static Entreprise entreprise(Long id) {
        Entreprise entreprise = new Entreprise("Acme", "Sfax", "contact@acme.tn", null, "IT");
        entreprise.setId(id);
        return entreprise;
    }

    // Stage valide avec le statut demandé ; l'encadrant peut être null
    static Stage stage(Long id, StatutStage statut, Etudiant etudiant, Enseignant enseignant) {
        Stage stage = new Stage("Application web", null, DEBUT, FIN, TypeStage.PFE, etudiant, entreprise(9L));
        stage.setId(id);
        stage.setStatut(statut);
        stage.setEnseignant(enseignant);
        return stage;
    }
}
