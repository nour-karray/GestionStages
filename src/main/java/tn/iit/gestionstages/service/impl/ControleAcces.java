package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Contrôles d'accès communs aux services de suivi pédagogique.
 * L'identité de l'acteur doit provenir d'une couche d'authentification fiable
 * (session) lors de l'intégration : ces contrôles ne l'authentifient pas.
 */
@Component
public class ControleAcces {

    private final StageRepository stageRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ControleAcces(StageRepository stageRepository, UtilisateurRepository utilisateurRepository) {
        this.stageRepository = stageRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Stage trouverStage(Long stageId) {
        Controles.exigerId(stageId, "le stage");
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable : " + stageId));
    }

    // Consultation : administrateur, étudiant du stage ou encadrant du stage
    public void verifierConsultation(Stage stage, Long utilisateurId) {
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : " + utilisateurId));
        boolean autorise = utilisateur instanceof Administrateur
                || stage.getEtudiant().getId().equals(utilisateurId)
                || (stage.getEnseignant() != null && stage.getEnseignant().getId().equals(utilisateurId));
        if (!utilisateur.isActif() || !autorise) {
            throw new AccesMetierRefuseException("Cet utilisateur n'a pas accès à ce stage");
        }
    }

    public void verifierEtudiantDuStage(Stage stage, Long etudiantId) {
        Controles.exigerId(etudiantId, "l'étudiant");
        if (!stage.getEtudiant().getId().equals(etudiantId) || !stage.getEtudiant().isActif()) {
            throw new AccesMetierRefuseException("Ce stage n'appartient pas à cet étudiant");
        }
    }

    public void verifierEncadrant(Stage stage, Long enseignantId) {
        Controles.exigerId(enseignantId, "l'enseignant");
        if (stage.getEnseignant() == null || !stage.getEnseignant().getId().equals(enseignantId)
                || !stage.getEnseignant().isActif()) {
            throw new AccesMetierRefuseException("Cet enseignant n'encadre pas ce stage");
        }
    }
}
