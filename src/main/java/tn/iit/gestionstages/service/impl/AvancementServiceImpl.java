package tn.iit.gestionstages.service.impl;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Avancement;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.service.AvancementService;

@Service
@Transactional
public class AvancementServiceImpl implements AvancementService {

    private final AvancementRepository avancementRepository;
    private final ControleAcces controleAcces;

    public AvancementServiceImpl(AvancementRepository avancementRepository, ControleAcces controleAcces) {
        this.avancementRepository = avancementRepository;
        this.controleAcces = controleAcces;
    }

    @Override
    public Avancement declarerAvancement(Long stageId, Long etudiantId, String description, int pourcentage) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(etudiantId, "l'étudiant");
        String texte = Controles.exigerTexte(description, "La description", Controles.TEXTE_LONG);
        if (pourcentage < 0 || pourcentage > 100) {
            throw new RegleMetierException("Le pourcentage doit être compris entre 0 et 100");
        }
        Stage stage = controleAcces.trouverStage(stageId);
        controleAcces.verifierEtudiantDuStage(stage, etudiantId);
        Controles.exigerStageEnCours(stage);
        return avancementRepository.save(new Avancement(texte, pourcentage, stage));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Avancement> consulterHistoriqueAvancement(Long stageId, Long utilisateurId, int page, int taille) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = Controles.pagination(page, taille);
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        return avancementRepository.findByStage_IdOrderByDateDeclarationDescIdDesc(stageId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Avancement> consulterDernierAvancement(Long stageId, Long utilisateurId) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        return avancementRepository.findFirstByStage_IdOrderByDateDeclarationDescIdDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public int consulterAvancementActuel(Long stageId, Long utilisateurId) {
        return consulterDernierAvancement(stageId, utilisateurId)
                .map(Avancement::getPourcentage)
                .orElse(0);
    }
}
