package tn.iit.gestionstages.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Observation;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.service.EtapeService;

@Service
@Transactional
public class EtapeServiceImpl implements EtapeService {

    private final EtapeRepository etapeRepository;
    private final ObservationRepository observationRepository;
    private final ControleAcces controleAcces;

    public EtapeServiceImpl(
            EtapeRepository etapeRepository,
            ObservationRepository observationRepository,
            ControleAcces controleAcces) {
        this.etapeRepository = etapeRepository;
        this.observationRepository = observationRepository;
        this.controleAcces = controleAcces;
    }

    // Une étape peut être préparée tant que le stage n'est ni terminé ni annulé (EN_ATTENTE compris)
    @Override
    public Etape ajouterEtape(Etape etape, Long stageId, Long enseignantId) {
        Controles.exiger(etape, "L'étape");
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(enseignantId, "l'enseignant");
        Stage stage = controleAcces.trouverStage(stageId);
        controleAcces.verifierEncadrant(stage, enseignantId);
        Controles.exigerStageOuvert(stage);
        verifierChamps(etape, stage);
        etape.setId(null);
        etape.setStage(stage);
        etape.setStatut(StatutEtape.A_FAIRE);
        etape.setValidePar(null);
        etape.setDateValidation(null);
        return etapeRepository.save(etape);
    }

    // Une étape validée, ou soumise et en attente de décision, n'est pas modifiable :
    // sinon le contenu pourrait changer après (ou pendant) la validation
    @Override
    public Etape modifierEtape(Long etapeId, Etape etape, Long enseignantId) {
        Controles.exiger(etape, "L'étape");
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(enseignantId, "l'enseignant");
        Etape existante = trouverEtape(etapeId);
        controleAcces.verifierEncadrant(existante.getStage(), enseignantId);
        Controles.exigerStageOuvert(existante.getStage());
        if (existante.getStatut() == StatutEtape.VALIDEE) {
            throw new RegleMetierException("Une étape validée ne peut plus être modifiée");
        }
        if (existante.getStatut() == StatutEtape.EN_ATTENTE) {
            throw new RegleMetierException(
                    "Une étape soumise ne peut pas être modifiée avant la décision de l'encadrant");
        }
        verifierChamps(etape, existante.getStage());
        existante.setTitre(etape.getTitre());
        existante.setDescription(etape.getDescription());
        existante.setDateEcheance(etape.getDateEcheance());
        return etapeRepository.save(existante);
    }

    @Override
    public Etape commencerEtape(Long etapeId, Long etudiantId) {
        Etape etape = trouverEtapeEtudiant(etapeId, etudiantId);
        if (etape.getStatut() != StatutEtape.A_FAIRE && etape.getStatut() != StatutEtape.A_CORRIGER) {
            throw new RegleMetierException("Cette étape ne peut pas être commencée");
        }
        etape.setStatut(StatutEtape.EN_COURS);
        return etapeRepository.save(etape);
    }

    @Override
    public Etape soumettreEtape(Long etapeId, Long etudiantId) {
        Etape etape = trouverEtapeEtudiant(etapeId, etudiantId);
        if (etape.getStatut() != StatutEtape.EN_COURS) {
            throw new RegleMetierException("Seule une étape en cours peut être soumise");
        }
        etape.setStatut(StatutEtape.EN_ATTENTE);
        return etapeRepository.save(etape);
    }

    @Override
    public Etape validerEtape(Long etapeId, Long enseignantId) {
        Etape etape = trouverEtapeSoumise(etapeId, enseignantId);
        etape.setStatut(StatutEtape.VALIDEE);
        etape.setValidePar(etape.getStage().getEnseignant());
        etape.setDateValidation(LocalDateTime.now());
        return etapeRepository.save(etape);
    }

    // Le changement de statut et l'observation associée sont écrits dans la même transaction :
    // si la création de l'observation échoue, l'étape reste EN_ATTENTE
    @Override
    public Etape demanderCorrection(Long etapeId, Long enseignantId, String commentaire, String recommandation) {
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(enseignantId, "l'enseignant");
        String texte = Controles.exigerTexte(commentaire, "Le commentaire", Controles.TEXTE_LONG);
        String conseil = Controles.texteFacultatif(recommandation, "La recommandation", Controles.TEXTE_LONG);
        Etape etape = trouverEtapeSoumise(etapeId, enseignantId);
        etape.setStatut(StatutEtape.A_CORRIGER);
        Etape corrigee = etapeRepository.saveAndFlush(etape);
        observationRepository.save(new Observation(texte, conseil, etape.getStage(),
                etape.getStage().getEnseignant(), etape));
        return corrigee;
    }

    @Override
    @Transactional(readOnly = true)
    public Etape consulterEtape(Long etapeId, Long utilisateurId) {
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Etape etape = trouverEtape(etapeId);
        controleAcces.verifierConsultation(etape.getStage(), utilisateurId);
        return etape;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etape> listerEtapesParStage(Long stageId, Long utilisateurId, int page, int taille) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = paginer(page, taille);
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        return etapeRepository.findByStage_Id(stageId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etape> listerEtapesParStatut(Long stageId, Long utilisateurId, StatutEtape statut,
                                             int page, int taille) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Controles.exiger(statut, "Le statut");
        Pageable pageable = paginer(page, taille);
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        return etapeRepository.findByStage_IdAndStatut(stageId, statut, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public double calculerProgressionValidee(Long stageId, Long utilisateurId) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        long total = etapeRepository.countByStage_Id(stageId);
        if (total == 0) {
            return 0;
        }
        return etapeRepository.countByStage_IdAndStatut(stageId, StatutEtape.VALIDEE) * 100.0 / total;
    }

    private Etape trouverEtape(Long etapeId) {
        return etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Etape introuvable : " + etapeId));
    }

    // Étape d'un stage en cours appartenant à l'étudiant
    private Etape trouverEtapeEtudiant(Long etapeId, Long etudiantId) {
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(etudiantId, "l'étudiant");
        Etape etape = trouverEtape(etapeId);
        controleAcces.verifierEtudiantDuStage(etape.getStage(), etudiantId);
        Controles.exigerStageEnCours(etape.getStage());
        return etape;
    }

    // Étape soumise d'un stage en cours encadré par l'enseignant
    private Etape trouverEtapeSoumise(Long etapeId, Long enseignantId) {
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(enseignantId, "l'enseignant");
        Etape etape = trouverEtape(etapeId);
        controleAcces.verifierEncadrant(etape.getStage(), enseignantId);
        Controles.exigerStageEnCours(etape.getStage());
        if (etape.getStatut() != StatutEtape.EN_ATTENTE) {
            throw new RegleMetierException("Cette étape n'est pas en attente de validation");
        }
        return etape;
    }

    // Nettoie et vérifie les champs saisis ; l'échéance reste dans la période du stage
    // (sans exiger que le stage soit déjà en cours, pour permettre la préparation)
    private void verifierChamps(Etape etape, Stage stage) {
        etape.setTitre(Controles.exigerTexte(etape.getTitre(), "Le titre", 200));
        etape.setDescription(Controles.texteFacultatif(etape.getDescription(), "La description",
                Controles.TEXTE_LONG));
        LocalDate echeance = etape.getDateEcheance();
        if (echeance != null
                && (echeance.isBefore(stage.getDateDebut()) || echeance.isAfter(stage.getDateFin()))) {
            throw new RegleMetierException(
                    "L'échéance doit être comprise entre la date de début et la date de fin du stage");
        }
    }

    private Pageable paginer(int page, int taille) {
        return Controles.pagination(page, taille, Sort.by("dateEcheance", "id"));
    }
}
