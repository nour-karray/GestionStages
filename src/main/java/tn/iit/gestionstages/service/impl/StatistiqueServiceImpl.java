package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StatistiqueService;

@Service
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public StatistiqueServiceImpl(
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    // Les comptes désactivés sont inclus dans les totaux
    @Override
    public long compterEtudiants() {
        return etudiantRepository.count();
    }

    @Override
    public long compterEnseignants() {
        return enseignantRepository.count();
    }

    @Override
    public long compterEntreprises() {
        return entrepriseRepository.count();
    }

    @Override
    public long compterStages() {
        return stageRepository.count();
    }

    @Override
    public long compterStagesParStatut(StatutStage statut) {
        Controles.exiger(statut, "Le statut");
        return stageRepository.countByStatut(statut);
    }

    @Override
    public long compterStagesParType(TypeStage typeStage) {
        Controles.exiger(typeStage, "Le type de stage");
        return stageRepository.countByTypeStage(typeStage);
    }

    // Même population que StageService.listerStagesSansEncadrant : EN_ATTENTE sans enseignant
    @Override
    public long compterStagesSansEncadrant() {
        return stageRepository.countByEnseignantIsNullAndStatut(StatutStage.EN_ATTENTE);
    }

    @Override
    public long compterStagesParEntreprise(Long entrepriseId) {
        Controles.exigerId(entrepriseId, "l'entreprise");
        if (!entrepriseRepository.existsById(entrepriseId)) {
            throw new RessourceIntrouvableException("Entreprise introuvable : " + entrepriseId);
        }
        return stageRepository.countByEntrepriseId(entrepriseId);
    }

    @Override
    public long compterStagesParEnseignant(Long enseignantId) {
        Controles.exigerId(enseignantId, "l'enseignant");
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new RessourceIntrouvableException("Enseignant introuvable : " + enseignantId);
        }
        return stageRepository.countByEnseignantId(enseignantId);
    }
}
