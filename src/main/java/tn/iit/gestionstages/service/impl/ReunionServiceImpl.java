package tn.iit.gestionstages.service.impl;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.service.ReunionService;

@Service
@Transactional
public class ReunionServiceImpl implements ReunionService {

    private final ReunionRepository reunionRepository;
    private final EnseignantRepository enseignantRepository;
    private final ControleAcces controleAcces;

    public ReunionServiceImpl(
            ReunionRepository reunionRepository,
            EnseignantRepository enseignantRepository,
            ControleAcces controleAcces) {
        this.reunionRepository = reunionRepository;
        this.enseignantRepository = enseignantRepository;
        this.controleAcces = controleAcces;
    }

    @Override
    public Reunion planifierReunion(Reunion reunion, Long stageId, Long enseignantId) {
        Controles.exiger(reunion, "La réunion");
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(enseignantId, "l'enseignant");
        Stage stage = controleAcces.trouverStage(stageId);
        controleAcces.verifierEncadrant(stage, enseignantId);
        Controles.exigerStageOuvert(stage);
        verifierChamps(reunion);
        reunion.setId(null);
        reunion.setStage(stage);
        reunion.setStatut(StatutReunion.PLANIFIEE);
        reunion.setCompteRendu(null);
        return reunionRepository.save(reunion);
    }

    @Override
    public Reunion modifierReunion(Long reunionId, Reunion reunion, Long enseignantId) {
        Controles.exiger(reunion, "La réunion");
        Reunion existante = trouverReunionPlanifiee(reunionId, enseignantId);
        verifierChamps(reunion);
        existante.setObjet(reunion.getObjet());
        existante.setDateHeure(reunion.getDateHeure());
        existante.setLieu(reunion.getLieu());
        return reunionRepository.save(existante);
    }

    @Override
    public Reunion annulerReunion(Long reunionId, Long enseignantId) {
        Reunion reunion = trouverReunionPlanifiee(reunionId, enseignantId);
        reunion.setStatut(StatutReunion.ANNULEE);
        return reunionRepository.save(reunion);
    }

    @Override
    public Reunion enregistrerCompteRendu(Long reunionId, Long enseignantId, String compteRendu) {
        String texte = Controles.exigerTexte(compteRendu, "Le compte rendu", Controles.TEXTE_LONG);
        Reunion reunion = trouverReunionPlanifiee(reunionId, enseignantId);
        reunion.setCompteRendu(texte);
        reunion.setStatut(StatutReunion.REALISEE);
        return reunionRepository.save(reunion);
    }

    @Override
    @Transactional(readOnly = true)
    public Reunion consulterReunion(Long reunionId, Long utilisateurId) {
        Controles.exigerId(reunionId, "la réunion");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Reunion reunion = trouverReunion(reunionId);
        controleAcces.verifierConsultation(reunion.getStage(), utilisateurId);
        return reunion;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Reunion> listerReunionsParStage(Long stageId, Long utilisateurId, StatutReunion statut,
                                                int page, int taille) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = Controles.pagination(page, taille);
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        if (statut == null) {
            return reunionRepository.findByStage_IdOrderByDateHeureAscIdAsc(stageId, pageable);
        }
        return reunionRepository.findByStage_IdAndStatutOrderByDateHeureAscIdAsc(stageId, statut, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Reunion> listerReunionsParEnseignant(Long enseignantId, int page, int taille) {
        Controles.exigerId(enseignantId, "l'enseignant");
        Pageable pageable = Controles.pagination(page, taille);
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new RessourceIntrouvableException("Enseignant introuvable : " + enseignantId);
        }
        return reunionRepository.findByStage_Enseignant_IdOrderByDateHeureAscIdAsc(enseignantId, pageable);
    }

    private Reunion trouverReunion(Long reunionId) {
        return reunionRepository.findById(reunionId)
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion introuvable : " + reunionId));
    }

    // Point central des écritures par un utilisateur : encadrant actif du stage, stage non clos,
    // réunion encore planifiée. La consultation historique n'est pas concernée.
    private Reunion trouverReunionPlanifiee(Long reunionId, Long enseignantId) {
        Controles.exigerId(reunionId, "la réunion");
        Controles.exigerId(enseignantId, "l'enseignant");
        Reunion reunion = trouverReunion(reunionId);
        controleAcces.verifierEncadrant(reunion.getStage(), enseignantId);
        Controles.exigerStageOuvert(reunion.getStage());
        if (reunion.getStatut() != StatutReunion.PLANIFIEE) {
            throw new RegleMetierException("Cette réunion n'est plus planifiée");
        }
        return reunion;
    }

    // Nettoie et vérifie les champs saisis (la date doit être dans le futur : choix du projet)
    private void verifierChamps(Reunion reunion) {
        reunion.setObjet(Controles.exigerTexte(reunion.getObjet(), "L'objet de la réunion", 200));
        reunion.setLieu(Controles.texteFacultatif(reunion.getLieu(), "Le lieu", 500));
        LocalDateTime dateHeure = reunion.getDateHeure();
        if (dateHeure == null) {
            throw new RegleMetierException("La date et l'heure de la réunion sont obligatoires");
        }
        if (!dateHeure.isAfter(LocalDateTime.now())) {
            throw new RegleMetierException("La réunion doit être planifiée dans le futur");
        }
    }
}
