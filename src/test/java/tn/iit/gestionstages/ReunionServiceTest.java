package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.impl.ControleAcces;
import tn.iit.gestionstages.service.impl.ReunionServiceImpl;

@ExtendWith(MockitoExtension.class)
class ReunionServiceTest {
    @Mock ReunionRepository reunionRepository;
    @Mock EnseignantRepository enseignantRepository;
    @Mock StageRepository stageRepository;
    @Mock UtilisateurRepository utilisateurRepository;
    private ReunionServiceImpl service;
    private Stage stage;

    @BeforeEach void preparer() {
        service = new ReunionServiceImpl(reunionRepository, enseignantRepository,
                new ControleAcces(stageRepository, utilisateurRepository));
        stage = Donnees.stage(1L, StatutStage.EN_COURS, Donnees.etudiant(2L), Donnees.enseignant(3L));
        lenient().when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        lenient().when(reunionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    private Reunion reunion() { return new Reunion("Point", LocalDateTime.now().plusDays(2), "Sfax", stage); }
    private void reunionExistante(StatutReunion statut, StatutStage etatStage) {
        stage.setStatut(etatStage); Reunion r = reunion(); r.setId(5L); r.setStatut(statut);
        when(reunionRepository.findById(5L)).thenReturn(Optional.of(r));
    }

    @Test void planifieUneReunionValide() {
        Reunion r = service.planifierReunion(reunion(), 1L, 3L);
        assertThat(r.getStatut()).isEqualTo(StatutReunion.PLANIFIEE);
        assertThat(r.getStage()).isSameAs(stage);
    }
    @Test void refuseStageInexistant() {
        when(stageRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.planifierReunion(reunion(), 99L, 3L)).isInstanceOf(RuntimeException.class);
    }
    @Test void refuseEnseignantNonAffecteOuDesactive() {
        assertThatThrownBy(() -> service.planifierReunion(reunion(), 1L, 8L)).isInstanceOf(AccesMetierRefuseException.class);
        stage.getEnseignant().setActif(false);
        assertThatThrownBy(() -> service.planifierReunion(reunion(), 1L, 3L)).isInstanceOf(AccesMetierRefuseException.class);
    }
    @Test void refuseDatePassee() {
        Reunion r = new Reunion("Point", LocalDateTime.now().minusMinutes(1), null, stage);
        assertThatThrownBy(() -> service.planifierReunion(r, 1L, 3L)).isInstanceOf(RegleMetierException.class);
    }
    @Test void modifieAnnuleEtSaisitCompteRendu() {
        reunionExistante(StatutReunion.PLANIFIEE, StatutStage.EN_COURS);
        Reunion modif = new Reunion("Nouveau", LocalDateTime.now().plusDays(3), "Bureau", stage);
        assertThat(service.modifierReunion(5L, modif, 3L).getObjet()).isEqualTo("Nouveau");
        assertThat(service.annulerReunion(5L, 3L).getStatut()).isEqualTo(StatutReunion.ANNULEE);
        reunionExistante(StatutReunion.PLANIFIEE, StatutStage.EN_COURS);
        assertThat(service.enregistrerCompteRendu(5L, 3L, "Compte rendu").getStatut()).isEqualTo(StatutReunion.REALISEE);
    }
    @Test void refuseModificationAnnuleeOuStageClos() {
        reunionExistante(StatutReunion.ANNULEE, StatutStage.EN_COURS);
        assertThatThrownBy(() -> service.modifierReunion(5L, reunion(), 3L)).isInstanceOf(RegleMetierException.class);
        reunionExistante(StatutReunion.PLANIFIEE, StatutStage.TERMINE);
        assertThatThrownBy(() -> service.modifierReunion(5L, reunion(), 3L)).isInstanceOf(RegleMetierException.class);
        reunionExistante(StatutReunion.PLANIFIEE, StatutStage.ANNULE);
        assertThatThrownBy(() -> service.modifierReunion(5L, reunion(), 3L)).isInstanceOf(RegleMetierException.class);
    }
    @Test void consulteEtPagine() {
        Reunion r = reunion(); r.setId(5L); when(reunionRepository.findById(5L)).thenReturn(Optional.of(r));
        when(utilisateurRepository.findById(2L)).thenReturn(Optional.of(Donnees.etudiant(2L)));
        assertThat(service.consulterReunion(5L, 2L)).isSameAs(r);
        when(reunionRepository.findByStage_IdOrderByDateHeureAscIdAsc(eq(1L), any())).thenReturn(new PageImpl<>(java.util.List.of(r)));
        assertThat(service.listerReunionsParStage(1L, 2L, null, 0, 10)).hasSize(1);
        verify(reunionRepository).findByStage_IdOrderByDateHeureAscIdAsc(eq(1L), any(PageRequest.class));
    }
}
