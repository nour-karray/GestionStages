package tn.iit.gestionstages.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.IdentifiantsInvalidesException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.AuthentificationService;

@Service
@Transactional(readOnly = true)
public class AuthentificationServiceImpl implements AuthentificationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    // Injection de dépendance par constructeur
    @Autowired
    public AuthentificationServiceImpl(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Même message dans tous les cas d'échec : on ne révèle pas quels emails existent
    @Override
    public Utilisateur authentifier(String email, String motDePasse) {
        return utilisateurRepository.findByEmailIgnoreCase(Controles.normaliserEmail(email))
                .filter(Utilisateur::isActif)
                .filter(utilisateur -> passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse()))
                .orElseThrow(() -> new IdentifiantsInvalidesException("Email ou mot de passe incorrect"));
    }

    @Override
    public boolean estActif(Long utilisateurId) {
        return utilisateurRepository.findById(utilisateurId).map(Utilisateur::isActif).orElse(false);
    }

    @Override
    public boolean emailExiste(String email) {
        return utilisateurRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    @Transactional
    public Administrateur creerAdministrateur(Administrateur administrateur) {
        administrateur.setEmail(Controles.normaliserEmail(administrateur.getEmail()));
        administrateur.setMotDePasse(passwordEncoder.encode(administrateur.getMotDePasse()));
        return utilisateurRepository.save(administrateur);
    }

    @Override
    @Transactional
    public void definirMotDePasse(Long utilisateurId, String motDePasse) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + utilisateurId));
        utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
        utilisateurRepository.save(utilisateur);
    }
}
