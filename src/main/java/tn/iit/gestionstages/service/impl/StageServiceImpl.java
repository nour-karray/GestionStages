package tn.iit.gestionstages.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StageService;

@Service
@Transactional
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final ReunionRepository reunionRepository;
    private final ControleAcces controleAcces;

    public StageServiceImpl(
            StageRepository stageRepository,
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            EntrepriseRepository entrepriseRepository,
            ReunionRepository reunionRepository,
            ControleAcces controleAcces) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.reunionRepository = reunionRepository;
        this.controleAcces = controleAcces;
    }

    // ===== Gestion principale =====

    // Le verrou sur l'étudiant sérialise la création avec la désactivation du compte
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Stage ajouterStage(Stage stage, Long etudiantId, Long entrepriseId) {
        Controles.exiger(stage, "Le stage");
        Controles.exigerId(etudiantId, "l'étudiant");
        Controles.exigerId(entrepriseId, "l'entreprise");
        verifierChamps(stage);
        Etudiant etudiant = etudiantRepository.findWithLockById(etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Etudiant introuvable : " + etudiantId));
        if (!etudiant.isActif()) {
            throw new RegleMetierException("Le compte de cet étudiant est désactivé");
        }
        stage.setId(null);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(trouverEntreprise(entrepriseId));
        stage.setEnseignant(null);
        stage.setStatut(StatutStage.EN_ATTENTE);
        return stageRepository.save(stage);
    }

    @Override
    public Stage modifierStage(Long id, Stage stage, Long entrepriseId) {
        Controles.exigerId(id, "le stage");
        Controles.exiger(stage, "Le stage");
        Controles.exigerId(entrepriseId, "l'entreprise");
        Stage existant = consulterStage(id);
        Controles.exigerStageOuvert(existant);
        verifierChamps(stage);
        existant.setSujet(stage.getSujet());
        existant.setDescription(stage.getDescription());
        existant.setDateDebut(stage.getDateDebut());
        existant.setDateFin(stage.getDateFin());
        existant.setTypeStage(stage.getTypeStage());
        existant.setEntreprise(trouverEntreprise(entrepriseId));
        return stageRepository.save(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Stage consulterStage(Long id) {
        Controles.exigerId(id, "le stage");
        return stageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStages(int page, int taille) {
        return stageRepository.findAll(paginer(page, taille));
    }

    // Même population que StatistiqueService.compterStagesSansEncadrant
    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesSansEncadrant(int page, int taille) {
        return stageRepository.findByEnseignantIsNullAndStatut(StatutStage.EN_ATTENTE, paginer(page, taille));
    }

    // ===== Affectation des enseignants =====

    @Override
    public Stage affecterEnseignant(Long stageId, Long enseignantId) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(enseignantId, "l'enseignant");
        Stage stage = consulterStage(stageId);
        if (stage.getStatut() != StatutStage.EN_ATTENTE || stage.getEnseignant() != null) {
            throw new RegleMetierException("Affectation réservée à un stage en attente sans encadrant");
        }
        exigerEtudiantActif(stage);
        stage.setEnseignant(trouverEnseignantActif(enseignantId));
        return stageRepository.save(stage);
    }

    @Override
    public Stage reaffecterEnseignant(Long stageId, Long nouvelEnseignantId) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(nouvelEnseignantId, "le nouvel enseignant");
        Stage stage = consulterStage(stageId);
        Controles.exigerStageOuvert(stage);
        if (stage.getEnseignant() == null) {
            throw new RegleMetierException("Ce stage n'a pas encore d'encadrant");
        }
        if (stage.getEnseignant().getId().equals(nouvelEnseignantId)) {
            throw new RegleMetierException("Cet enseignant encadre déjà ce stage");
        }
        exigerEtudiantActif(stage);
        stage.setEnseignant(trouverEnseignantActif(nouvelEnseignantId));
        return stageRepository.save(stage);
    }

    // ===== Cycle de vie =====

    /*
     * Démarrage protégé contre les demandes simultanées :
     * 1. une première lecture du stage donne l'étudiant concerné ;
     * 2. l'étudiant est verrouillé (verrou conservé jusqu'à la fin de la transaction) ;
     * 3. tout est revérifié sous verrou. L'isolation READ_COMMITTED garantit que ces lectures
     *    voient les stages déjà validés par une transaction concurrente (en REPEATABLE READ,
     *    la lecture initiale figerait un instantané périmé).
     * Le champ de version du stage détecte en plus une modification concurrente du stage lui-même.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Stage demarrerStage(Long stageId) {
        Stage stage = consulterStage(stageId);
        Long etudiantId = stage.getEtudiant().getId();
        Etudiant etudiant = etudiantRepository.findWithLockById(etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Etudiant introuvable : " + etudiantId));

        if (!stageRepository.existsByIdAndStatut(stageId, StatutStage.EN_ATTENTE)) {
            throw new RegleMetierException("Seul un stage en attente peut être démarré");
        }
        if (!etudiant.isActif()) {
            throw new RegleMetierException("Le compte de cet étudiant est désactivé");
        }
        Enseignant encadrant = stage.getEnseignant();
        if (encadrant == null) {
            throw new RegleMetierException("Un encadrant doit être affecté avant le démarrage");
        }
        if (!encadrant.isActif()) {
            throw new RegleMetierException("Le compte de l'encadrant est désactivé");
        }
        if (stageRepository.existsByEtudiantIdAndStatutAndIdNot(etudiantId, StatutStage.EN_COURS, stageId)) {
            throw new RegleMetierException("Cet étudiant a déjà un stage en cours");
        }
        stage.setStatut(StatutStage.EN_COURS);
        return stageRepository.save(stage);
    }

    @Override
    public Stage terminerStage(Long stageId) {
        Stage stage = consulterStage(stageId);
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException("Seul un stage en cours peut être terminé");
        }
        return cloturer(stage, StatutStage.TERMINE);
    }

    @Override
    public Stage annulerStage(Long stageId) {
        Stage stage = consulterStage(stageId);
        Controles.exigerStageOuvert(stage);
        return cloturer(stage, StatutStage.ANNULE);
    }

    // ===== Consultations selon les acteurs =====

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParEtudiant(Long etudiantId, int page, int taille) {
        Controles.exigerId(etudiantId, "l'étudiant");
        Pageable pageable = paginer(page, taille);
        exigerEtudiantExistant(etudiantId);
        return stageRepository.findByEtudiantId(etudiantId, pageable);
    }

    // Un identifiant null ne doit jamais retourner les stages sans encadrant
    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParEnseignant(Long enseignantId, int page, int taille) {
        Controles.exigerId(enseignantId, "l'enseignant");
        Pageable pageable = paginer(page, taille);
        exigerEnseignantExistant(enseignantId);
        return stageRepository.findByEnseignantId(enseignantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParEntreprise(Long entrepriseId, int page, int taille) {
        Controles.exigerId(entrepriseId, "l'entreprise");
        Pageable pageable = paginer(page, taille);
        trouverEntreprise(entrepriseId);
        return stageRepository.findByEntrepriseId(entrepriseId, pageable);
    }

    // Stage existant, compte existant et actif, lien réel entre les deux.
    // L'identité de l'étudiant doit provenir d'une authentification fiable lors de l'intégration.
    @Override
    @Transactional(readOnly = true)
    public Stage consulterStageEtudiant(Long stageId, Long etudiantId) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(etudiantId, "l'étudiant");
        Stage stage = consulterStage(stageId);
        exigerEtudiantExistant(etudiantId);
        controleAcces.verifierEtudiantDuStage(stage, etudiantId);
        return stage;
    }

    // Stage existant, compte existant et actif, enseignant réellement affecté au stage
    @Override
    @Transactional(readOnly = true)
    public Stage consulterStageEnseignant(Long stageId, Long enseignantId) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(enseignantId, "l'enseignant");
        Stage stage = consulterStage(stageId);
        exigerEnseignantExistant(enseignantId);
        controleAcces.verifierEncadrant(stage, enseignantId);
        return stage;
    }

    // ===== Recherche et filtrage =====

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> rechercherStages(String critere, String mc, int page, int taille) {
        String choix = Controles.exigerTexte(critere, "Le critère de recherche", 50);
        Pageable pageable = paginer(page, taille);
        String motCle = mc == null ? "" : mc.trim();
        switch (choix) {
            case "sujet":
                return stageRepository.findBySujetContainingIgnoreCase(motCle, pageable);
            case "nomEtudiant":
                return stageRepository.findByEtudiant_NomContainingIgnoreCase(motCle, pageable);
            case "prenomEtudiant":
                return stageRepository.findByEtudiant_PrenomContainingIgnoreCase(motCle, pageable);
            case "matricule":
                return stageRepository.findByEtudiant_MatriculeContainingIgnoreCase(motCle, pageable);
            case "entreprise":
                return stageRepository.findByEntreprise_RaisonSocialeContainingIgnoreCase(motCle, pageable);
            case "nomEnseignant":
                return stageRepository.findByEnseignant_NomContainingIgnoreCase(motCle, pageable);
            case "prenomEnseignant":
                return stageRepository.findByEnseignant_PrenomContainingIgnoreCase(motCle, pageable);
            default:
                throw new RegleMetierException("Critère de recherche inconnu : " + choix);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParStatut(StatutStage statut, int page, int taille) {
        Controles.exiger(statut, "Le statut");
        return stageRepository.findByStatut(statut, paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParType(TypeStage typeStage, int page, int taille) {
        Controles.exiger(typeStage, "Le type de stage");
        return stageRepository.findByTypeStage(typeStage, paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParEnseignantEtStatut(Long enseignantId, StatutStage statut, int page, int taille) {
        Controles.exigerId(enseignantId, "l'enseignant");
        Controles.exiger(statut, "Le statut");
        Pageable pageable = paginer(page, taille);
        exigerEnseignantExistant(enseignantId);
        return stageRepository.findByEnseignantIdAndStatut(enseignantId, statut, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> listerStagesParEtudiantEtStatut(Long etudiantId, StatutStage statut, int page, int taille) {
        Controles.exigerId(etudiantId, "l'étudiant");
        Controles.exiger(statut, "Le statut");
        Pageable pageable = paginer(page, taille);
        exigerEtudiantExistant(etudiantId);
        return stageRepository.findByEtudiantIdAndStatut(etudiantId, statut, pageable);
    }

    // ===== Méthodes privées =====

    // Clôture (TERMINE ou ANNULE) dans la transaction en cours : les réunions encore planifiées sont
    // annulées et écrites en base avant le changement de statut. Si une écriture échoue, tout est annulé.
    // Réunions réalisées ou déjà annulées, observations, livrables, avancements et étapes sont conservés.
    private Stage cloturer(Stage stage, StatutStage statutFinal) {
        List<Reunion> planifiees = reunionRepository.findByStage_IdAndStatut(stage.getId(), StatutReunion.PLANIFIEE);
        for (Reunion reunion : planifiees) {
            reunion.setStatut(StatutReunion.ANNULEE);
        }
        reunionRepository.saveAllAndFlush(planifiees);
        stage.setStatut(statutFinal);
        return stageRepository.save(stage);
    }

    // Nettoie et vérifie les champs saisis du stage
    private void verifierChamps(Stage stage) {
        stage.setSujet(Controles.exigerTexte(stage.getSujet(), "Le sujet", 255));
        stage.setDescription(Controles.texteFacultatif(stage.getDescription(), "La description", Controles.TEXTE_LONG));
        Controles.exiger(stage.getTypeStage(), "Le type de stage");
        verifierDates(stage.getDateDebut(), stage.getDateFin());
    }

    private void verifierDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new RegleMetierException("Les dates de début et de fin sont obligatoires");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new RegleMetierException("La date de fin doit être postérieure à la date de début");
        }
    }

    private void exigerEtudiantActif(Stage stage) {
        if (!stage.getEtudiant().isActif()) {
            throw new RegleMetierException("Le compte de l'étudiant de ce stage est désactivé");
        }
    }

    private void exigerEtudiantExistant(Long etudiantId) {
        if (!etudiantRepository.existsById(etudiantId)) {
            throw new RessourceIntrouvableException("Etudiant introuvable : " + etudiantId);
        }
    }

    private void exigerEnseignantExistant(Long enseignantId) {
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new RessourceIntrouvableException("Enseignant introuvable : " + enseignantId);
        }
    }

    private Entreprise trouverEntreprise(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable : " + id));
    }

    private Enseignant trouverEnseignantActif(Long id) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable : " + id));
        if (!enseignant.isActif()) {
            throw new RegleMetierException("Le compte de cet enseignant est désactivé");
        }
        return enseignant;
    }

    private Pageable paginer(int page, int taille) {
        return Controles.pagination(page, taille, Sort.by(Sort.Direction.DESC, "dateDebut", "id"));
    }
}
