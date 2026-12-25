package tn.iit.gestionstages.service;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Utilisateur;

/**
 * Contrat métier pour la connexion. Utilisable par l'API REST et par les contrôleurs MVC.
 */
public interface AuthentificationService {

    // Retourne l'utilisateur si l'email et le mot de passe sont corrects et le compte actif
    Utilisateur authentifier(String email, String motDePasse);

    boolean estActif(Long utilisateurId);

    // ===== Initialisation au démarrage (aucun écran ne crée d'administrateur) =====

    boolean emailExiste(String email);

    // Le mot de passe reçu en clair est haché avant l'enregistrement
    Administrateur creerAdministrateur(Administrateur administrateur);

    // Remplace le mot de passe d'un compte sans contrôle de longueur : réservé aux comptes de démonstration
    void definirMotDePasse(Long utilisateurId, String motDePasse);
}
