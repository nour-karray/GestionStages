package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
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
class ObservationServiceTest {
    @Mock ObservationRepository repository; @Mock EtapeRepository etapeRepository; @Mock EnseignantRepository enseignantRepository; @Mock StageRepository stageRepository; @Mock UtilisateurRepository utilisateurRepository;
    private ObservationServiceImpl service; private Stage stage; private Etape etape;
    @BeforeEach void preparer() { service = new ObservationServiceImpl(repository, etapeRepository, enseignantRepository, new ControleAcces(stageRepository, utilisateurRepository)); stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L)); etape = new Etape("Etape", null, Donnees.DEBUT, stage); etape.setId(4L); lenient().when(stageRepository.findById(1L)).thenReturn(Optional.of(stage)); lenient().when(etapeRepository.findByIdAndStage_Id(4L, 1L)).thenReturn(Optional.of(etape)); lenient().when(repository.save(any())).thenAnswer(i -> i.getArgument(0)); }
    @Test void ajouteObservationAvecOuSansEtapeEtRecommandation() { Observation o = service.ajouterObservation(1L, 3L, null, "Commentaire", null); assertThat(o.getEnseignant()).isSameAs(stage.getEnseignant()); assertThat(o.getEtape()).isNull(); assertThat(service.ajouterObservation(1L, 3L, 4L, "Commentaire", "Conseil").getEtape()).isSameAs(etape); }
    @Test void refuseCommentaireAbsentEnseignantNonAffecteDesactiveOuStageClos() { assertThatThrownBy(() -> service.ajouterObservation(1L, 3L, null, "", null)).isInstanceOf(RegleMetierException.class); assertThatThrownBy(() -> service.ajouterObservation(1L, 8L, null, "x", null)).isInstanceOf(AccesMetierRefuseException.class); stage.getEnseignant().setActif(false); assertThatThrownBy(() -> service.ajouterObservation(1L, 3L, null, "x", null)).isInstanceOf(AccesMetierRefuseException.class); stage.getEnseignant().setActif(true); stage.setStatut(StatutStage.TERMINE); assertThatThrownBy(() -> service.ajouterObservation(1L, 3L, null, "x", null)).isInstanceOf(RegleMetierException.class); stage.setStatut(StatutStage.ANNULE); assertThatThrownBy(() -> service.ajouterObservation(1L, 3L, null, "x", null)).isInstanceOf(RegleMetierException.class); }
    @Test void refuseEtapeDunAutreStageEtConserveAuteur() { when(etapeRepository.findByIdAndStage_Id(8L, 1L)).thenReturn(Optional.empty()); assertThatThrownBy(() -> service.ajouterObservation(1L, 3L, 8L, "x", null)).isInstanceOf(RessourceIntrouvableException.class); Observation o = service.ajouterObservation(1L, 3L, null, "x", "y"); Enseignant ancien = o.getEnseignant(); stage.setEnseignant(Donnees.enseignant(9L)); assertThat(o.getEnseignant()).isSameAs(ancien); }
    @Test void consulteSelonLesDroitsEtPagine() { Observation o = new Observation("x", null, stage, stage.getEnseignant(), null); o.setId(5L); when(repository.findById(5L)).thenReturn(Optional.of(o)); when(utilisateurRepository.findById(2L)).thenReturn(Optional.of(Donnees.etudiant(2L))); assertThat(service.consulterObservation(5L, 2L)).isSameAs(o); when(utilisateurRepository.findById(8L)).thenReturn(Optional.of(Donnees.etudiant(8L))); assertThatThrownBy(() -> service.consulterObservation(5L, 8L)).isInstanceOf(AccesMetierRefuseException.class); when(repository.findByStage_IdOrderByDateCreationDescIdDesc(eq(1L), any())).thenReturn(new PageImpl<>(java.util.List.of(o))); assertThat(service.listerObservationsParStage(1L, 2L, 0, 5)).hasSize(1); }
}
