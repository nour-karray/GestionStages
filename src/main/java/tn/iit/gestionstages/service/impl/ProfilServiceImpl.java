package tn.iit.gestionstages.service.impl;

import jakarta.validation.Validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.ProfilService;

@Service
@Transactional
public class ProfilServiceImpl implements ProfilService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    // Injection de dépendance par constructeur
    @Autowired
    public ProfilServiceImpl(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                             Validator validator) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @Override
    @Transactional(readOnly = true)
    public Utilisateur consulterProfil(Long utilisateurId) {
        Controles.exigerId(utilisateurId, "l'utilisateur");
        return utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + utilisateurId));
    }

    @Override
    public Utilisateur modifierProfil(Long utilisateurId, String nom, String prenom, String email,
                                      String telephone, String fonction) {
        Utilisateur utilisateur = consulterProfil(utilisateurId);
        String nouvelEmail = Controles.normaliserEmail(email);
        // Contrôlé avant de modifier l'entité, pour renvoyer un message clair
        if (utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(nouvelEmail, utilisateurId)) {
            throw new DonneeDupliqueeException("Email déjà utilisé : " + nouvelEmail);
        }
        utilisateur.setNom(Controles.nettoyer(nom));
        utilisateur.setPrenom(Controles.nettoyer(prenom));
        utilisateur.setEmail(nouvelEmail);
        if (utilisateur instanceof Etudiant etudiant) {
            etudiant.setTelephone(Controles.nettoyerFacultatif(telephone));
        } else if (utilisateur instanceof Enseignant enseignant) {
            enseignant.setTelephone(Controles.nettoyerFacultatif(telephone));
        } else if (utilisateur instanceof Administrateur administrateur) {
            administrateur.setFonction(Controles.nettoyerFacultatif(fonction));
        }
        Controles.valider(validator, utilisateur, "motDePasse");
        return utilisateurRepository.save(utilisateur);
    }

    @Override
    public void changerMotDePasse(Long utilisateurId, String motDePasseActuel, String nouveauMotDePasse) {
        Utilisateur utilisateur = consulterProfil(utilisateurId);
        if (motDePasseActuel == null || !passwordEncoder.matches(motDePasseActuel, utilisateur.getMotDePasse())) {
            throw new RegleMetierException("Le mot de passe actuel est incorrect");
        }
        Controles.verifierMotDePasse(nouveauMotDePasse);
        if (nouveauMotDePasse.equals(motDePasseActuel)) {
            throw new RegleMetierException("Le nouveau mot de passe doit être différent de l'actuel");
        }
        utilisateur.setMotDePasse(passwordEncoder.encode(nouveauMotDePasse));
        utilisateurRepository.save(utilisateur);
    }
}
