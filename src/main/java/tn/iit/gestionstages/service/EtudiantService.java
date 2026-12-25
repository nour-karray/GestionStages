package tn.iit.gestionstages.service;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Etudiant;

/**
 * Contrat métier pour la gestion des étudiants.
 */
public interface EtudiantService {

    Etudiant ajouterEtudiant(Etudiant etudiant);

    Etudiant modifierEtudiant(Long id, Etudiant etudiant);

    Etudiant consulterEtudiant(Long id);

    Page<Etudiant> listerEtudiants(int page, int taille);

    // Recherche par nom, prénom ou matricule
    Page<Etudiant> rechercherEtudiants(String mc, int page, int taille);

    Page<Etudiant> listerEtudiantsParSpecialite(String specialite, int page, int taille);

    Page<Etudiant> listerEtudiantsParNiveau(String niveau, int page, int taille);

    // Étudiants dont au moins un stage référence encore cet enseignant (stages terminés ou annulés compris).
    // Les anciennes affectations remplacées par une réaffectation ne sont pas retrouvées.
    Page<Etudiant> listerEtudiantsParEnseignant(Long enseignantId, int page, int taille);

    // Désactive le compte sans supprimer l'historique pédagogique
    void desactiverEtudiant(Long id);

    // Suppression physique refusée si l'étudiant possède au moins un stage
    void supprimerEtudiant(Long id);
}
