package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Enseignant;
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
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.impl.ControleAcces;
import tn.iit.gestionstages.service.impl.StageServiceImpl;

@ExtendWith(MockitoExtension.class)
class StageServiceTest {

    @Mock
    private StageRepository stageRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ReunionRepository reunionRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    private StageServiceImpl stageService;

    @BeforeEach
    void preparer() {
        stageService = new StageServiceImpl(stageRepository, etudiantRepository, enseignantRepository,
                entrepriseRepository, reunionRepository, new ControleAcces(stageRepository, utilisateurRepository));
    }

    // Première lecture du stage puis verrou sur l'étudiant, comme dans demarrerStage
    private void preparerDemarrage(Stage stage, Etudiant etudiant) {
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(etudiantRepository.findWithLockById(etudiant.getId())).thenReturn(Optional.of(etudiant));
    }

    // ===== Création et dates =====

    @Test
    void refuseUneDateDeFinAnterieure() {
        Stage stage = new Stage("Sujet", null, LocalDate.of(2027, 3, 1), LocalDate.of(2027, 1, 1),
                TypeStage.PFE, null, null);

        assertThrows(RegleMetierException.class, () -> stageService.ajouterStage(stage, 1L, 1L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void refuseDeuxDatesIdentiques() {
        Stage stage = new Stage("Sujet", null, Donnees.DEBUT, Donnees.DEBUT, TypeStage.PFE, null, null);

        assertThrows(RegleMetierException.class, () -> stageService.ajouterStage(stage, 1L, 1L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void creeUnStageEnAttenteSansEncadrant() {
        Etudiant etudiant = Donnees.etudiant(2L);
        when(etudiantRepository.findWithLockById(2L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(9L)).thenReturn(Optional.of(Donnees.entreprise(9L)));
        when(stageRepository.save(any(Stage.class))).thenAnswer(appel -> appel.getArgument(0));
        Stage nouveau = new Stage("  Application web  ", "   ", Donnees.DEBUT, Donnees.FIN,
                TypeStage.PFE, null, null);

        Stage resultat = stageService.ajouterStage(nouveau, 2L, 9L);

        assertThat(resultat.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
        assertThat(resultat.getSujet()).isEqualTo("Application web");
        assertThat(resultat.getDescription()).isNull();
        assertThat(resultat.getEnseignant()).isNull();
        assertThat(resultat.getEtudiant()).isSameAs(etudiant);
    }

    @Test
    void refuseDeCreerUnStagePourUnEtudiantDesactive() {
        Etudiant etudiant = Donnees.etudiant(2L);
        etudiant.setActif(false);
        when(etudiantRepository.findWithLockById(2L)).thenReturn(Optional.of(etudiant));
        Stage nouveau = new Stage("Sujet", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, null, null);

        assertThrows(RegleMetierException.class, () -> stageService.ajouterStage(nouveau, 2L, 9L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void refuseDeModifierUnStageTermine() {
        Stage stage = Donnees.stage(1L, StatutStage.TERMINE, Donnees.etudiant(2L), Donnees.enseignant(3L));
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        Stage modifications = new Stage("Autre sujet", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, null, null);

        assertThrows(RegleMetierException.class, () -> stageService.modifierStage(1L, modifications, 9L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void modifieUnStageOuvertSansToucherAuStatutNiAuxActeurs() {
        Etudiant etudiant = Donnees.etudiant(2L);
        Enseignant enseignant = Donnees.enseignant(3L);
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, etudiant, enseignant);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(entrepriseRepository.findById(9L)).thenReturn(Optional.of(Donnees.entreprise(9L)));
        when(stageRepository.save(stage)).thenReturn(stage);
        Stage modifications = new Stage("Nouveau sujet", "Details", Donnees.DEBUT, Donnees.FIN,
                TypeStage.INITIATION, null, null);

        Stage resultat = stageService.modifierStage(1L, modifications, 9L);

        assertThat(resultat.getSujet()).isEqualTo("Nouveau sujet");
        assertThat(resultat.getTypeStage()).isEqualTo(TypeStage.INITIATION);
        assertThat(resultat.getStatut()).isEqualTo(StatutStage.EN_COURS);
        assertThat(resultat.getEtudiant()).isSameAs(etudiant);
        assertThat(resultat.getEnseignant()).isSameAs(enseignant);
    }

    // ===== Affectation =====

    @Test
    void affecteUnEncadrantActifEnGardantLeStageEnAttente() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, Donnees.etudiant(2L), null);
        Enseignant enseignant = Donnees.enseignant(3L);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(enseignant));
        when(stageRepository.save(stage)).thenReturn(stage);

        Stage resultat = stageService.affecterEnseignant(1L, 3L);

        assertThat(resultat.getEnseignant()).isSameAs(enseignant);
        assertThat(resultat.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
    }

    @Test
    void refuseDAffecterUnEncadrantQuandLEtudiantEstDesactive() {
        Etudiant etudiant = Donnees.etudiant(2L);
        etudiant.setActif(false);
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, null);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        assertThrows(RegleMetierException.class, () -> stageService.affecterEnseignant(1L, 3L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void refuseDAffecterUnEnseignantDesactive() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, Donnees.etudiant(2L), null);
        Enseignant enseignant = Donnees.enseignant(3L);
        enseignant.setActif(false);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(enseignant));

        assertThrows(RegleMetierException.class, () -> stageService.affecterEnseignant(1L, 3L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void reaffecteUnStageEnCoursAUnAutreEncadrant() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        Enseignant nouveau = Donnees.enseignant(4L);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(4L)).thenReturn(Optional.of(nouveau));
        when(stageRepository.save(stage)).thenReturn(stage);

        assertThat(stageService.reaffecterEnseignant(1L, 4L).getEnseignant()).isSameAs(nouveau);
    }

    @Test
    void refuseDeReaffecterQuandLEtudiantEstDesactiveOuLeStageEstClos() {
        Etudiant inactif = Donnees.etudiant(2L);
        inactif.setActif(false);
        Stage stageEtudiantInactif = Donnees.stage(1L, StatutStage.EN_COURS, inactif, Donnees.enseignant(3L));
        Stage stageTermine = Donnees.stage(5L, StatutStage.TERMINE, Donnees.etudiant(6L), Donnees.enseignant(3L));
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stageEtudiantInactif));
        when(stageRepository.findById(5L)).thenReturn(Optional.of(stageTermine));

        assertThrows(RegleMetierException.class, () -> stageService.reaffecterEnseignant(1L, 4L));
        assertThrows(RegleMetierException.class, () -> stageService.reaffecterEnseignant(5L, 4L));
        verify(stageRepository, never()).save(any());
    }

    // ===== Démarrage =====

    @Test
    void refuseDeDemarrerSansEncadrant() {
        Etudiant etudiant = Donnees.etudiant(2L);
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, null);
        preparerDemarrage(stage, etudiant);
        when(stageRepository.existsByIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> stageService.demarrerStage(1L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void demarreUnStageValideApresAvoirVerrouilleLEtudiant() {
        Etudiant etudiant = Donnees.etudiant(2L);
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, Donnees.enseignant(3L));
        preparerDemarrage(stage, etudiant);
        when(stageRepository.existsByIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(true);
        when(stageRepository.existsByEtudiantIdAndStatutAndIdNot(2L, StatutStage.EN_COURS, 1L)).thenReturn(false);
        when(stageRepository.save(stage)).thenReturn(stage);

        assertEquals(StatutStage.EN_COURS, stageService.demarrerStage(1L).getStatut());

        // Le verrou est pris avant la vérification de l'absence d'un autre stage en cours
        InOrder ordre = inOrder(etudiantRepository, stageRepository);
        ordre.verify(etudiantRepository).findWithLockById(2L);
        ordre.verify(stageRepository).existsByEtudiantIdAndStatutAndIdNot(2L, StatutStage.EN_COURS, 1L);
        ordre.verify(stageRepository).save(stage);
    }

    @Test
    void refuseUnDoubleDemarrageDuMemeEtudiant() {
        Etudiant etudiant = Donnees.etudiant(2L);
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, Donnees.enseignant(3L));
        preparerDemarrage(stage, etudiant);
        when(stageRepository.existsByIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(true);
        when(stageRepository.existsByEtudiantIdAndStatutAndIdNot(2L, StatutStage.EN_COURS, 1L)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> stageService.demarrerStage(1L));
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
        verify(stageRepository, never()).save(any());
    }

    @Test
    void refuseDeDemarrerUnStageDejaDemarreParUneTransactionConcurrente() {
        Etudiant etudiant = Donnees.etudiant(2L);
        // En mémoire le stage paraît en attente, mais la base (relue sous verrou) dit le contraire
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, Donnees.enseignant(3L));
        preparerDemarrage(stage, etudiant);
        when(stageRepository.existsByIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(false);

        assertThrows(RegleMetierException.class, () -> stageService.demarrerStage(1L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void refuseDeDemarrerPourUnEtudiantDesactive() {
        Etudiant etudiant = Donnees.etudiant(2L);
        etudiant.setActif(false);
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, Donnees.enseignant(3L));
        preparerDemarrage(stage, etudiant);
        when(stageRepository.existsByIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> stageService.demarrerStage(1L));
        verify(stageRepository, never()).save(any());
    }

    @Test
    void refuseDeDemarrerAvecUnEncadrantDesactive() {
        Etudiant etudiant = Donnees.etudiant(2L);
        Enseignant encadrant = Donnees.enseignant(3L);
        encadrant.setActif(false);
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, etudiant, encadrant);
        preparerDemarrage(stage, etudiant);
        when(stageRepository.existsByIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> stageService.demarrerStage(1L));
        verify(stageRepository, never()).save(any());
    }

    // ===== Clôture =====

    @Test
    void termineUnStageEnAnnulantSesReunionsPlanifieesDansLaMemeTransaction() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        Reunion premiere = new Reunion("Point 1", LocalDateTime.now().plusDays(2), null, stage);
        Reunion seconde = new Reunion("Point 2", LocalDateTime.now().plusDays(5), null, stage);
        List<Reunion> planifiees = List.of(premiere, seconde);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(reunionRepository.findByStage_IdAndStatut(1L, StatutReunion.PLANIFIEE)).thenReturn(planifiees);
        when(stageRepository.save(stage)).thenReturn(stage);

        Stage resultat = stageService.terminerStage(1L);

        assertThat(resultat.getStatut()).isEqualTo(StatutStage.TERMINE);
        assertThat(premiere.getStatut()).isEqualTo(StatutReunion.ANNULEE);
        assertThat(seconde.getStatut()).isEqualTo(StatutReunion.ANNULEE);
        // Les réunions réalisées ou déjà annulées ne sont jamais chargées pour modification
        verify(reunionRepository, never()).findByStage_IdAndStatut(1L, StatutReunion.REALISEE);
        verify(reunionRepository, never()).findByStage_IdAndStatut(1L, StatutReunion.ANNULEE);
        InOrder ordre = inOrder(reunionRepository, stageRepository);
        ordre.verify(reunionRepository).saveAllAndFlush(planifiees);
        ordre.verify(stageRepository).save(stage);
    }

    @Test
    void annuleUnStageEnAttenteEtSesReunionsPlanifiees() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_ATTENTE, Donnees.etudiant(2L), null);
        Reunion reunion = new Reunion("Point", LocalDateTime.now().plusDays(2), null, stage);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(reunionRepository.findByStage_IdAndStatut(1L, StatutReunion.PLANIFIEE)).thenReturn(List.of(reunion));
        when(stageRepository.save(stage)).thenReturn(stage);

        assertThat(stageService.annulerStage(1L).getStatut()).isEqualTo(StatutStage.ANNULE);
        assertThat(reunion.getStatut()).isEqualTo(StatutReunion.ANNULEE);
    }

    @Test
    void refuseDeTerminerUnStageQuiNEstPasEnCoursEtDAnnulerUnStageClos() {
        Stage enAttente = Donnees.stage(1L, StatutStage.EN_ATTENTE, Donnees.etudiant(2L), null);
        Stage termine = Donnees.stage(5L, StatutStage.TERMINE, Donnees.etudiant(6L), null);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(enAttente));
        when(stageRepository.findById(5L)).thenReturn(Optional.of(termine));

        assertThrows(RegleMetierException.class, () -> stageService.terminerStage(1L));
        assertThrows(RegleMetierException.class, () -> stageService.annulerStage(5L));
        verify(reunionRepository, never()).saveAllAndFlush(any());
        verify(stageRepository, never()).save(any());
    }

    // ===== Consultations ciblées =====

    @Test
    void consulteSonPropreStageEtudiant() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(etudiantRepository.existsById(2L)).thenReturn(true);

        assertThat(stageService.consulterStageEtudiant(1L, 2L)).isSameAs(stage);
    }

    @Test
    void refuseLaConsultationDuStageDUnAutreEtudiantOuDUnCompteDesactive() {
        Etudiant inactif = Donnees.etudiant(2L);
        inactif.setActif(false);
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        Stage stageInactif = Donnees.stage(4L, StatutStage.EN_COURS, inactif, Donnees.enseignant(3L));
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(stageRepository.findById(4L)).thenReturn(Optional.of(stageInactif));
        when(etudiantRepository.existsById(7L)).thenReturn(true);
        when(etudiantRepository.existsById(2L)).thenReturn(true);

        assertThrows(AccesMetierRefuseException.class, () -> stageService.consulterStageEtudiant(1L, 7L));
        assertThrows(AccesMetierRefuseException.class, () -> stageService.consulterStageEtudiant(4L, 2L));
    }

    @Test
    void signaleUnEtudiantOuUnStageInexistantEtLesIdentifiantsInvalides() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(stageRepository.findById(99L)).thenReturn(Optional.empty());
        when(etudiantRepository.existsById(8L)).thenReturn(false);

        assertThrows(RessourceIntrouvableException.class, () -> stageService.consulterStageEtudiant(1L, 8L));
        assertThrows(RessourceIntrouvableException.class, () -> stageService.consulterStageEtudiant(99L, 2L));
        assertThrows(RegleMetierException.class, () -> stageService.consulterStageEtudiant(null, 2L));
        assertThrows(RegleMetierException.class, () -> stageService.consulterStageEtudiant(1L, 0L));
    }

    @Test
    void consulteLeStageDeSonEncadrantMaisPasCeluiDUnAutreEnseignant() {
        Stage stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.existsById(3L)).thenReturn(true);
        when(enseignantRepository.existsById(4L)).thenReturn(true);

        assertThat(stageService.consulterStageEnseignant(1L, 3L)).isSameAs(stage);
        assertThrows(AccesMetierRefuseException.class, () -> stageService.consulterStageEnseignant(1L, 4L));
    }

    @Test
    void refuseLaConsultationParUnEnseignantDesactiveOuSurUnStageSansEncadrant() {
        Enseignant inactif = Donnees.enseignant(3L);
        inactif.setActif(false);
        Stage stageInactif = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), inactif);
        Stage stageSansEncadrant = Donnees.stage(4L, StatutStage.EN_ATTENTE, Donnees.etudiant(2L), null);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stageInactif));
        when(stageRepository.findById(4L)).thenReturn(Optional.of(stageSansEncadrant));
        when(enseignantRepository.existsById(3L)).thenReturn(true);

        assertThrows(AccesMetierRefuseException.class, () -> stageService.consulterStageEnseignant(1L, 3L));
        assertThrows(AccesMetierRefuseException.class, () -> stageService.consulterStageEnseignant(4L, 3L));
    }

    // ===== Listes, recherche et paramètres obligatoires =====

    @Test
    void listerParEnseignantNullNeRetourneJamaisLesStagesSansEncadrant() {
        assertThrows(RegleMetierException.class, () -> stageService.listerStagesParEnseignant(null, 0, 10));
        assertThrows(RegleMetierException.class,
                () -> stageService.listerStagesParEnseignantEtStatut(null, StatutStage.EN_COURS, 0, 10));
        verifyNoInteractions(stageRepository);
    }

    @Test
    void enseignantExistantSansStageDonneUnePageVideEtInexistantLeveUneErreur() {
        when(enseignantRepository.existsById(3L)).thenReturn(true);
        when(enseignantRepository.existsById(4L)).thenReturn(false);
        when(stageRepository.findByEnseignantId(eq(3L), any(Pageable.class))).thenReturn(Page.empty());

        assertThat(stageService.listerStagesParEnseignant(3L, 0, 10)).isEmpty();
        assertThrows(RessourceIntrouvableException.class, () -> stageService.listerStagesParEnseignant(4L, 0, 10));
    }

    @Test
    void laListeSansEncadrantEtLeCompteurUtilisentLaMemePopulation() {
        when(stageRepository.findByEnseignantIsNullAndStatut(eq(StatutStage.EN_ATTENTE), any(Pageable.class)))
                .thenReturn(Page.empty());

        assertThat(stageService.listerStagesSansEncadrant(0, 10)).isEmpty();

        verify(stageRepository).findByEnseignantIsNullAndStatut(eq(StatutStage.EN_ATTENTE), any(Pageable.class));
    }

    @Test
    void refuseUnePaginationIncorrecteEtLesEnumerationsNulles() {
        assertThrows(RegleMetierException.class, () -> stageService.listerStages(-1, 10));
        assertThrows(RegleMetierException.class, () -> stageService.listerStages(0, 0));
        assertThrows(RegleMetierException.class, () -> stageService.listerStagesParStatut(null, 0, 10));
        assertThrows(RegleMetierException.class, () -> stageService.listerStagesParType(null, 0, 10));
        verifyNoInteractions(stageRepository);
    }

    @Test
    void rechercheSelonUnCritereExplicite() {
        when(stageRepository.findBySujetContainingIgnoreCase(eq("web"), any(Pageable.class)))
                .thenReturn(Page.empty());

        assertThat(stageService.rechercherStages(" sujet ", " web ", 0, 5)).isEmpty();
        assertThatThrownBy(() -> stageService.rechercherStages("inconnu", "x", 0, 5))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> stageService.rechercherStages(null, "x", 0, 5))
                .isInstanceOf(RegleMetierException.class);
    }
}
