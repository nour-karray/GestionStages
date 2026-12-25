package tn.iit.gestionstages.service;

import tn.iit.gestionstages.model.Utilisateur;

/**
 * Contrat métier pour la connexion. Utilisable par l'API REST et par les contrôleurs MVC.
 */
public interface AuthentificationService {

    // Retourne l'utilisateur si l'email et le mot de passe sont corrects et le compte actif
    Utilisateur authentifier(String email, String motDePasse);

    boolean estActif(Long utilisateurId);
}
