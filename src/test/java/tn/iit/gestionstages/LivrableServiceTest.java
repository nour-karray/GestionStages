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
class LivrableServiceTest {
    @Mock LivrableRepository repository; @Mock EtapeRepository etapeRepository; @Mock StageRepository stageRepository; @Mock UtilisateurRepository utilisateurRepository;
    private LivrableServiceImpl service; private Stage stage; private Etape etape;
    @BeforeEach void preparer() { service = new LivrableServiceImpl(repository, etapeRepository, new ControleAcces(stageRepository, utilisateurRepository)); stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L)); etape = new Etape("Etape", null, Donnees.DEBUT, stage); etape.setId(4L); lenient().when(stageRepository.findById(1L)).thenReturn(Optional.of(stage)); lenient().when(etapeRepository.findByIdAndStage_Id(4L, 1L)).thenReturn(Optional.of(etape)); lenient().when(repository.save(any())).thenAnswer(i -> i.getArgument(0)); }
    private Livrable livrable(String description, String lien) { return new Livrable("Rapport", description, lien, null, null); }
    @Test void accepteDescriptionLienEtEtapeFacultative() { assertThat(service.deposerLivrable(livrable("texte", null), 1L, 2L, null).getDescription()).isEqualTo("texte"); assertThat(service.deposerLivrable(livrable(null, "https://example.org/a"), 1L, 2L, null).getLien()).isEqualTo("https://example.org/a"); assertThat(service.deposerLivrable(livrable("texte", "http://example.org"), 1L, 2L, 4L).getEtape()).isSameAs(etape); }
    @Test void refuseSansContenuEtLiensDangereux() { assertThatThrownBy(() -> service.deposerLivrable(livrable(null, null), 1L, 2L, null)).isInstanceOf(RegleMetierException.class); for (String url : new String[]{"not-url", "javascript:alert(1)", "data:text/plain,x", "file:///tmp/a"}) assertThatThrownBy(() -> service.deposerLivrable(livrable(null, url), 1L, 2L, null)).isInstanceOf(RegleMetierException.class); }
    @Test void refuseEtapeEtrangereEtEtudiantOuStageInvalide() { when(etapeRepository.findByIdAndStage_Id(8L, 1L)).thenReturn(Optional.empty()); assertThatThrownBy(() -> service.deposerLivrable(livrable("x", null), 1L, 2L, 8L)).isInstanceOf(RessourceIntrouvableException.class); assertThatThrownBy(() -> service.deposerLivrable(livrable("x", null), 1L, 8L, null)).isInstanceOf(AccesMetierRefuseException.class); stage.setStatut(StatutStage.TERMINE); assertThatThrownBy(() -> service.deposerLivrable(livrable("x", null), 1L, 2L, null)).isInstanceOf(RegleMetierException.class); stage.setStatut(StatutStage.ANNULE); assertThatThrownBy(() -> service.deposerLivrable(livrable("x", null), 1L, 2L, null)).isInstanceOf(RegleMetierException.class); }
    @Test void consulteAutoriseEtRefuseEtPagine() { Livrable l = livrable("x", null); l.setId(7L); l.setStage(stage); when(repository.findById(7L)).thenReturn(Optional.of(l)); when(utilisateurRepository.findById(2L)).thenReturn(Optional.of(Donnees.etudiant(2L))); assertThat(service.consulterLivrable(7L, 2L)).isSameAs(l); when(utilisateurRepository.findById(8L)).thenReturn(Optional.of(Donnees.etudiant(8L))); assertThatThrownBy(() -> service.consulterLivrable(7L, 8L)).isInstanceOf(AccesMetierRefuseException.class); when(repository.findByStage_IdOrderByDateDepotDescIdDesc(eq(1L), any())).thenReturn(new PageImpl<>(java.util.List.of(l))); assertThat(service.listerLivrablesParStage(1L, 2L, 0, 10)).hasSize(1); }
}
