package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import tn.iit.gestionstages.exception.*;
import tn.iit.gestionstages.model.*;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.impl.*;

@ExtendWith(MockitoExtension.class)
class EtapeServiceTest {
    @Mock EtapeRepository repository; @Mock ObservationRepository observationRepository; @Mock StageRepository stageRepository; @Mock UtilisateurRepository utilisateurRepository;
    private EtapeServiceImpl service; private Stage stage; private Etape etape;
    @BeforeEach void preparer() { service = new EtapeServiceImpl(repository, observationRepository, new ControleAcces(stageRepository, utilisateurRepository)); stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L)); etape = new Etape("Etape", "desc", Donnees.DEBUT, stage); etape.setId(4L); lenient().when(stageRepository.findById(1L)).thenReturn(Optional.of(stage)); lenient().when(repository.findById(4L)).thenReturn(Optional.of(etape)); lenient().when(repository.save(any())).thenAnswer(i -> i.getArgument(0)); lenient().when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0)); }
    @Test void creeAvecStatutAFaireEtModifie() { Etape nouvelle = service.ajouterEtape(new Etape("  Titre ", "d", Donnees.FIN, null), 1L, 3L); assertThat(nouvelle.getStatut()).isEqualTo(StatutEtape.A_FAIRE); assertThat(nouvelle.getStage()).isSameAs(stage); assertThat(service.modifierEtape(4L, new Etape("Autre", "x", Donnees.FIN, null), 3L).getTitre()).isEqualTo("Autre"); }
    @Test void refuseModificationValideeOuEnAttenteEtStageClos() { etape.setStatut(StatutEtape.VALIDEE); assertThatThrownBy(() -> service.modifierEtape(4L, new Etape("x", null, null, null), 3L)).isInstanceOf(RegleMetierException.class); etape.setStatut(StatutEtape.EN_ATTENTE); assertThatThrownBy(() -> service.modifierEtape(4L, new Etape("x", null, null, null), 3L)).isInstanceOf(RegleMetierException.class); etape.setStatut(StatutEtape.A_FAIRE); stage.setStatut(StatutStage.TERMINE); assertThatThrownBy(() -> service.modifierEtape(4L, new Etape("x", null, null, null), 3L)).isInstanceOf(RegleMetierException.class); }
    @Test void executeTransitionsEtEnregistreValidateur() { etape.setStatut(StatutEtape.A_FAIRE); assertThat(service.commencerEtape(4L, 2L).getStatut()).isEqualTo(StatutEtape.EN_COURS); assertThat(service.soumettreEtape(4L, 2L).getStatut()).isEqualTo(StatutEtape.EN_ATTENTE); assertThat(service.validerEtape(4L, 3L).getStatut()).isEqualTo(StatutEtape.VALIDEE); assertThat(etape.getValidePar()).isSameAs(stage.getEnseignant()); assertThat(etape.getDateValidation()).isBeforeOrEqualTo(LocalDateTime.now()); }
    @Test void refuseValidationParAutreEnseignantEtTransitionsIncoherentes() { etape.setStatut(StatutEtape.A_FAIRE); assertThatThrownBy(() -> service.soumettreEtape(4L, 2L)).isInstanceOf(RegleMetierException.class); assertThatThrownBy(() -> service.validerEtape(4L, 8L)).isInstanceOf(AccesMetierRefuseException.class); assertThatThrownBy(() -> service.commencerEtape(4L, 8L)).isInstanceOf(AccesMetierRefuseException.class); }
    @Test void demandeCorrectionCreeObservationEtExigeCommentaire() { etape.setStatut(StatutEtape.EN_ATTENTE); assertThat(service.demanderCorrection(4L, 3L, "Corriger", "Conseil").getStatut()).isEqualTo(StatutEtape.A_CORRIGER); verify(observationRepository).save(any(Observation.class)); assertThatThrownBy(() -> service.demanderCorrection(4L, 3L, "", null)).isInstanceOf(RegleMetierException.class); }
    @Test void refuseEtudiantNonProprietaireEtProgression() { assertThatThrownBy(() -> service.commencerEtape(4L, 8L)).isInstanceOf(AccesMetierRefuseException.class); when(utilisateurRepository.findById(2L)).thenReturn(Optional.of(Donnees.etudiant(2L))); when(repository.countByStage_Id(1L)).thenReturn(0L); assertThat(service.calculerProgressionValidee(1L, 2L)).isZero(); when(repository.countByStage_Id(1L)).thenReturn(4L); when(repository.countByStage_IdAndStatut(1L, StatutEtape.VALIDEE)).thenReturn(3L); assertThat(service.calculerProgressionValidee(1L, 2L)).isEqualTo(75.0); when(repository.countByStage_IdAndStatut(1L, StatutEtape.VALIDEE)).thenReturn(4L); assertThat(service.calculerProgressionValidee(1L, 2L)).isEqualTo(100.0); when(repository.findByStage_Id(eq(1L), any())).thenReturn(new PageImpl<>(java.util.List.of(etape))); assertThat(service.listerEtapesParStage(1L, 2L, 0, 10)).hasSize(1); }
}
