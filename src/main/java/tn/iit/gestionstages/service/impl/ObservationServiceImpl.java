package tn.iit.gestionstages.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Observation;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.service.ObservationService;

@Service
@Transactional
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final EtapeRepository etapeRepository;
    private final EnseignantRepository enseignantRepository;
    private final ControleAcces controleAcces;

    public ObservationServiceImpl(
            ObservationRepository observationRepository,
            EtapeRepository etapeRepository,
            EnseignantRepository enseignantRepository,
            ControleAcces controleAcces) {
        this.observationRepository = observationRepository;
        this.etapeRepository = etapeRepository;
        this.enseignantRepository = enseignantRepository;
        this.controleAcces = controleAcces;
    }

    // Réservé à l'encadrant actif d'un stage EN_COURS. L'auteur enregistré est l'encadrant actuel ;
    // les observations déjà écrites par d'anciens encadrants restent attribuées à leur auteur.
    @Override
    public Observation ajouterObservation(Long stageId, Long enseignantId, Long etapeId,
                                          String commentaire, String recommandation) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(enseignantId, "l'enseignant");
        if (etapeId != null) {
            Controles.exigerId(etapeId, "l'étape");
        }
        String texte = Controles.exigerTexte(commentaire, "Le commentaire", Controles.TEXTE_LONG);
        String conseil = Controles.texteFacultatif(recommandation, "La recommandation", Controles.TEXTE_LONG);
        Stage stage = controleAcces.trouverStage(stageId);
        controleAcces.verifierEncadrant(stage, enseignantId);
        Controles.exigerStageEnCours(stage);
        Etape etape = null;
        if (etapeId != null) {
            etape = etapeRepository.findByIdAndStage_Id(etapeId, stageId)
                    .orElseThrow(() -> new RessourceIntrouvableException("Etape introuvable pour ce stage"));
        }
        return observationRepository.save(new Observation(texte, conseil, stage, stage.getEnseignant(), etape));
    }

    @Override
    @Transactional(readOnly = true)
    public Observation consulterObservation(Long observationId, Long utilisateurId) {
        Controles.exigerId(observationId, "l'observation");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new RessourceIntrouvableException("Observation introuvable : " + observationId));
        controleAcces.verifierConsultation(observation.getStage(), utilisateurId);
        return observation;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Observation> listerObservationsParStage(Long stageId, Long utilisateurId, int page, int taille) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = Controles.pagination(page, taille);
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        return observationRepository.findByStage_IdOrderByDateCreationDescIdDesc(stageId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Observation> listerObservationsParEtape(Long etapeId, Long utilisateurId, int page, int taille) {
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = Controles.pagination(page, taille);
        Etape etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Etape introuvable : " + etapeId));
        controleAcces.verifierConsultation(etape.getStage(), utilisateurId);
        return observationRepository.findByEtape_IdOrderByDateCreationDescIdDesc(etapeId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Observation> listerObservationsParEnseignant(Long enseignantId, int page, int taille) {
        Controles.exigerId(enseignantId, "l'enseignant");
        Pageable pageable = Controles.pagination(page, taille);
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new RessourceIntrouvableException("Enseignant introuvable : " + enseignantId);
        }
        return observationRepository.findByEnseignant_IdOrderByDateCreationDescIdDesc(enseignantId, pageable);
    }
}
