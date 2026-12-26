package tn.iit.gestionstages.service;

import tn.iit.gestionstages.model.Utilisateur;

/**
 * Contrat métier pour le profil de l'utilisateur connecté.
 */
public interface ProfilService {

    Utilisateur consulterProfil(Long utilisateurId);

    // telephone est ignoré pour un administrateur, fonction pour un étudiant ou un enseignant
    Utilisateur modifierProfil(Long utilisateurId, String nom, String prenom, String email,
                               String telephone, String fonction);

    // Refusé si le mot de passe actuel est incorrect
    void changerMotDePasse(Long utilisateurId, String motDePasseActuel, String nouveauMotDePasse);
}
