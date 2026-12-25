package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.gestionstages.exception.*;
import tn.iit.gestionstages.model.*;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.impl.StatistiqueServiceImpl;

@ExtendWith(MockitoExtension.class)
class StatistiqueServiceTest {
    @Mock EtudiantRepository etudiantRepository; @Mock EnseignantRepository enseignantRepository; @Mock EntrepriseRepository entrepriseRepository; @Mock StageRepository stageRepository;
    private StatistiqueServiceImpl service;
    @BeforeEach void preparer() { service = new StatistiqueServiceImpl(etudiantRepository, enseignantRepository, entrepriseRepository, stageRepository); }
    @Test void compteLesTotauxYComprisComptesDesactives() { when(etudiantRepository.count()).thenReturn(3L); when(enseignantRepository.count()).thenReturn(2L); when(entrepriseRepository.count()).thenReturn(4L); when(stageRepository.count()).thenReturn(7L); assertThat(service.compterEtudiants()).isEqualTo(3); assertThat(service.compterEnseignants()).isEqualTo(2); assertThat(service.compterEntreprises()).isEqualTo(4); assertThat(service.compterStages()).isEqualTo(7); verify(etudiantRepository).count(); verify(enseignantRepository).count(); }
    @Test void compteParStatutTypeEtSansEncadrantAvecMemesMethodesRepository() { when(stageRepository.countByStatut(StatutStage.EN_ATTENTE)).thenReturn(2L); when(stageRepository.countByTypeStage(TypeStage.PFE)).thenReturn(4L); when(stageRepository.countByEnseignantIsNullAndStatut(StatutStage.EN_ATTENTE)).thenReturn(2L); assertThat(service.compterStagesParStatut(StatutStage.EN_ATTENTE)).isEqualTo(2); assertThat(service.compterStagesParType(TypeStage.PFE)).isEqualTo(4); assertThat(service.compterStagesSansEncadrant()).isEqualTo(2); verify(stageRepository).countByEnseignantIsNullAndStatut(StatutStage.EN_ATTENTE); }
    @Test void refuseParametresNulsEtRessourcesInexistantes() { assertThatThrownBy(() -> service.compterStagesParStatut(null)).isInstanceOf(RegleMetierException.class); assertThatThrownBy(() -> service.compterStagesParType(null)).isInstanceOf(RegleMetierException.class); assertThatThrownBy(() -> service.compterStagesParEntreprise(null)).isInstanceOf(RegleMetierException.class); assertThatThrownBy(() -> service.compterStagesParEnseignant(null)).isInstanceOf(RegleMetierException.class); when(entrepriseRepository.existsById(9L)).thenReturn(false); when(enseignantRepository.existsById(8L)).thenReturn(false); assertThatThrownBy(() -> service.compterStagesParEntreprise(9L)).isInstanceOf(RessourceIntrouvableException.class); assertThatThrownBy(() -> service.compterStagesParEnseignant(8L)).isInstanceOf(RessourceIntrouvableException.class); }
    @Test void retourneZeroPourUneRessourceExistanteSansStage() { when(entrepriseRepository.existsById(9L)).thenReturn(true); when(enseignantRepository.existsById(8L)).thenReturn(true); when(stageRepository.countByEntrepriseId(9L)).thenReturn(0L); when(stageRepository.countByEnseignantId(8L)).thenReturn(0L); assertThat(service.compterStagesParEntreprise(9L)).isZero(); assertThat(service.compterStagesParEnseignant(8L)).isZero(); verify(stageRepository).countByEntrepriseId(9L); verify(stageRepository).countByEnseignantId(8L); }
}
