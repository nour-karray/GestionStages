package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.impl.ControleAcces;
import tn.iit.gestionstages.service.impl.EtapeServiceImpl;

/** Vérifie le rollback réel de la transaction JPA après le flush de l'étape. */
@DataJpaTest
@Import({EtapeServiceImpl.class, ControleAcces.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class EtapeTransactionTest {
    @Autowired private EtapeRepository etapeRepository;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private EtapeServiceImpl service;
    @MockBean private ObservationRepository observationRepository;
    private Long etapeId;

    @BeforeEach
    void preparer() {
        Etudiant etudiant = etudiantRepository.save(new Etudiant("Etu", "Rollback", "rollback@iit.tn", "hash",
                "RB-1", "Info", "3A", null));
        Enseignant enseignant = enseignantRepository.save(new Enseignant("Ens", "Rollback", "rollback-ens@iit.tn",
                "hash", "MA", "Info", null));
        Entreprise entreprise = entrepriseRepository.save(new Entreprise("Acme", "Sfax", "rollback-ent@tn.tn", null, "IT"));
        Stage stage = new Stage("Rollback", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, etudiant, entreprise);
        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);
        stage = stageRepository.save(stage);
        Etape etape = new Etape("A corriger", null, Donnees.DEBUT, stage);
        etape.setStatut(StatutEtape.EN_ATTENTE);
        etapeId = etapeRepository.save(etape).getId();
        when(observationRepository.save(any())).thenThrow(new IllegalStateException("échec simulé après flush JPA"));
    }

    @Test
    void annuleLeStatutDeLEtapeSiObservationEchoueApresFlush() {
        org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> service.demanderCorrection(etapeId, findTeacherId(), "Correction", null))
                .isInstanceOf(IllegalStateException.class);

        Etape relueDansUneNouvelleTransaction = etapeRepository.findById(etapeId).orElseThrow();
        assertThat(relueDansUneNouvelleTransaction.getStatut()).isEqualTo(StatutEtape.EN_ATTENTE);
    }

    private Long findTeacherId() {
        return enseignantRepository.findAll().stream()
                .filter(e -> "rollback-ens@iit.tn".equals(e.getEmail()))
                .findFirst().orElseThrow().getId();
    }
}
