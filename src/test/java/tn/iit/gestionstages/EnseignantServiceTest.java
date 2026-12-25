package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.impl.EnseignantServiceImpl;

@ExtendWith(MockitoExtension.class)
class EnseignantServiceTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private StageRepository stageRepository;

    @Mock
    private ObservationRepository observationRepository;

    @Mock
    private EtapeRepository etapeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private EnseignantServiceImpl enseignantService;

    @BeforeEach
    void preparer() {
        enseignantService = new EnseignantServiceImpl(enseignantRepository, utilisateurRepository,
                stageRepository, observationRepository, etapeRepository, passwordEncoder, VALIDATOR);
    }

    @Test
    void refuseUnEmailDejaUtilise() {
        when(utilisateurRepository.existsByEmailIgnoreCase("ahmed@iit.tn")).thenReturn(true);

        assertThatThrownBy(() -> enseignantService.ajouterEnseignant(Donnees.enseignant(null)))
                .isInstanceOf(DonneeDupliqueeException.class);
        verify(enseignantRepository, never()).save(any());
    }

    @Test
    void hacheLeMotDePasseEtNormaliseLEmail() {
        Enseignant enseignant = Donnees.enseignant(null);
        enseignant.setEmail(" AHMED@IIT.TN ");
        when(passwordEncoder.encode("secret123")).thenReturn("hache");
        when(enseignantRepository.save(enseignant)).thenReturn(enseignant);

        Enseignant resultat = enseignantService.ajouterEnseignant(enseignant);

        assertThat(resultat.getMotDePasse()).isEqualTo("hache");
        assertThat(resultat.getEmail()).isEqualTo("ahmed@iit.tn");
        verify(utilisateurRepository).existsByEmailIgnoreCase("ahmed@iit.tn");
    }

    @Test
    void refuseUnDepartementVide() {
        Enseignant enseignant = Donnees.enseignant(null);
        enseignant.setDepartement("  ");

        assertThatThrownBy(() -> enseignantService.ajouterEnseignant(enseignant))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("departement");
        verify(enseignantRepository, never()).save(any());
    }

    @Test
    void conserveLeHashLorsDeLaModification() {
        Enseignant existant = Donnees.enseignant(1L);
        existant.setMotDePasse("hache-existant");
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(enseignantRepository.save(existant)).thenReturn(existant);

        Enseignant modifications = Donnees.enseignant(null);
        modifications.setGrade("Professeur");
        modifications.setMotDePasse("nouveau-en-clair");

        Enseignant resultat = enseignantService.modifierEnseignant(1L, modifications);

        assertThat(resultat.getGrade()).isEqualTo("Professeur");
        assertThat(resultat.getMotDePasse()).isEqualTo("hache-existant");
        assertThat(resultat.getId()).isEqualTo(1L);
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void refuseDeDesactiverUnEnseignantAvecUnStageOuvert() {
        Enseignant enseignant = Donnees.enseignant(1L);
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));
        when(stageRepository.existsByEnseignantIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(false);
        when(stageRepository.existsByEnseignantIdAndStatut(1L, StatutStage.EN_COURS)).thenReturn(true);

        assertThatThrownBy(() -> enseignantService.desactiverEnseignant(1L))
                .isInstanceOf(RegleMetierException.class);
        assertThat(enseignant.isActif()).isTrue();
        verify(enseignantRepository, never()).save(any());
    }

    @Test
    void refuseDeSupprimerUnEnseignantAvecUnHistorique() {
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(Donnees.enseignant(1L)));
        when(stageRepository.existsByEnseignantId(1L)).thenReturn(false);
        when(observationRepository.existsByEnseignant_Id(1L)).thenReturn(true);

        assertThatThrownBy(() -> enseignantService.supprimerEnseignant(1L))
                .isInstanceOf(RegleMetierException.class);
        verify(enseignantRepository, never()).delete(any());
    }

    @Test
    void refuseLesEntreesInvalides() {
        assertThatThrownBy(() -> enseignantService.consulterEnseignant(null))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> enseignantService.listerEnseignants(0, -5))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> enseignantService.listerEnseignantsParDepartement(null, 0, 10))
                .isInstanceOf(RegleMetierException.class);
        verifyNoInteractions(enseignantRepository);
    }
}
