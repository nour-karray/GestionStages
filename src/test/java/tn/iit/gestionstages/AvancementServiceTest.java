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
import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.*;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.impl.*;

@ExtendWith(MockitoExtension.class)
class AvancementServiceTest {
    @Mock AvancementRepository repository; @Mock StageRepository stageRepository; @Mock UtilisateurRepository utilisateurRepository;
    private AvancementServiceImpl service; private Stage stage;
    @BeforeEach void preparer() { service = new AvancementServiceImpl(repository, new ControleAcces(stageRepository, utilisateurRepository)); stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L)); lenient().when(stageRepository.findById(1L)).thenReturn(Optional.of(stage)); lenient().when(repository.save(any())).thenAnswer(i -> i.getArgument(0)); }
    @Test void accepteBornesZeroEtCent() { assertThat(service.declarerAvancement(1L, 2L, "Début", 0).getPourcentage()).isZero(); assertThat(service.declarerAvancement(1L, 2L, "Fin", 100).getPourcentage()).isEqualTo(100); }
    @Test void refusePourcentageHorsBornes() { assertThatThrownBy(() -> service.declarerAvancement(1L, 2L, "x", -1)).isInstanceOf(RegleMetierException.class); assertThatThrownBy(() -> service.declarerAvancement(1L, 2L, "x", 101)).isInstanceOf(RegleMetierException.class); }
    @Test void refuseEtudiantNonProprietaireDesactiveEtStageClos() { assertThatThrownBy(() -> service.declarerAvancement(1L, 8L, "x", 20)).isInstanceOf(AccesMetierRefuseException.class); stage.getEtudiant().setActif(false); assertThatThrownBy(() -> service.declarerAvancement(1L, 2L, "x", 20)).isInstanceOf(AccesMetierRefuseException.class); stage.getEtudiant().setActif(true); stage.setStatut(StatutStage.TERMINE); assertThatThrownBy(() -> service.declarerAvancement(1L, 2L, "x", 20)).isInstanceOf(RegleMetierException.class); stage.setStatut(StatutStage.EN_ATTENTE); assertThatThrownBy(() -> service.declarerAvancement(1L, 2L, "x", 20)).isInstanceOf(RegleMetierException.class); }
    @Test void consulteDernierHistoriqueEtPagination() { when(utilisateurRepository.findById(2L)).thenReturn(Optional.of(Donnees.etudiant(2L))); Avancement a = new Avancement("x", 42, stage); when(repository.findFirstByStage_IdOrderByDateDeclarationDescIdDesc(1L)).thenReturn(Optional.of(a)); when(repository.findByStage_IdOrderByDateDeclarationDescIdDesc(eq(1L), any())).thenReturn(new PageImpl<>(java.util.List.of(a))); assertThat(service.consulterDernierAvancement(1L, 2L)).contains(a); assertThat(service.consulterAvancementActuel(1L, 2L)).isEqualTo(42); assertThat(service.consulterHistoriqueAvancement(1L, 2L, 0, 5)).hasSize(1); when(repository.findFirstByStage_IdOrderByDateDeclarationDescIdDesc(1L)).thenReturn(Optional.empty()); assertThat(service.consulterAvancementActuel(1L, 2L)).isZero(); }
}
