package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.impl.EtudiantServiceImpl;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private StageRepository stageRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private EtudiantServiceImpl etudiantService;

    @BeforeEach
    void preparer() {
        etudiantService = new EtudiantServiceImpl(etudiantRepository, enseignantRepository,
                utilisateurRepository, stageRepository, passwordEncoder, VALIDATOR);
    }

    private Etudiant nouvelEtudiant() {
        return new Etudiant("Ben Ali", "Sami", "sami@iit.tn", "secret123", "M001", "Info", "3A", null);
    }

    // ===== Scénarios d'origine =====

    @Test
    void refuseUnEmailDejaUtilise() {
        when(utilisateurRepository.existsByEmailIgnoreCase("sami@iit.tn")).thenReturn(true);

        assertThrows(DonneeDupliqueeException.class,
                () -> etudiantService.ajouterEtudiant(nouvelEtudiant()));
        verify(etudiantRepository, never()).save(any());
    }

    @Test
    void hacheLeMotDePasse() {
        Etudiant etudiant = nouvelEtudiant();
        when(passwordEncoder.encode("secret123")).thenReturn("hache");
        when(etudiantRepository.save(etudiant)).thenReturn(etudiant);

        assertEquals("hache", etudiantService.ajouterEtudiant(etudiant).getMotDePasse());
    }

    @Test
    void refuseDeSupprimerUnEtudiantAvecStage() {
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(nouvelEtudiant()));
        when(stageRepository.existsByEtudiantId(1L)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> etudiantService.supprimerEtudiant(1L));
        verify(etudiantRepository, never()).delete(any());
    }

    // ===== Comptes =====

    @Test
    void refuseUnMatriculeDuplique() {
        when(etudiantRepository.existsByMatriculeIgnoreCase("M001")).thenReturn(true);

        assertThrows(DonneeDupliqueeException.class,
                () -> etudiantService.ajouterEtudiant(nouvelEtudiant()));
        verify(etudiantRepository, never()).save(any());
    }

    @Test
    void normaliseEmailEtMatriculeAvantLesControlesDUnicite() {
        Etudiant etudiant = nouvelEtudiant();
        etudiant.setEmail("  SAMI@IIT.TN ");
        etudiant.setMatricule("  M001 ");
        when(passwordEncoder.encode("secret123")).thenReturn("hache");
        when(etudiantRepository.save(etudiant)).thenReturn(etudiant);

        Etudiant enregistre = etudiantService.ajouterEtudiant(etudiant);

        assertThat(enregistre.getEmail()).isEqualTo("sami@iit.tn");
        assertThat(enregistre.getMatricule()).isEqualTo("M001");
        verify(utilisateurRepository).existsByEmailIgnoreCase("sami@iit.tn");
        verify(etudiantRepository).existsByMatriculeIgnoreCase("M001");
    }

    @Test
    void refuseUnMotDePasseTropCourtOuTropLongEnOctets() {
        Etudiant court = nouvelEtudiant();
        court.setMotDePasse("abc");
        Etudiant trop73Octets = nouvelEtudiant();
        trop73Octets.setMotDePasse("a".repeat(73));

        assertThrows(RegleMetierException.class, () -> etudiantService.ajouterEtudiant(court));
        assertThrows(RegleMetierException.class, () -> etudiantService.ajouterEtudiant(trop73Octets));
        verify(passwordEncoder, never()).encode(any());
        verify(etudiantRepository, never()).save(any());
    }

    @Test
    void refuseUnEtudiantInvalideAvecUnMessageEnFrancais() {
        Etudiant etudiant = nouvelEtudiant();
        etudiant.setNom("   ");
        etudiant.setEmail("pas-un-email");

        assertThatThrownBy(() -> etudiantService.ajouterEtudiant(etudiant))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("nom")
                .hasMessageContaining("email");
        verify(etudiantRepository, never()).save(any());
    }

    @Test
    void conserveLeHashLorsDeLaModification() {
        Etudiant existant = nouvelEtudiant();
        existant.setId(1L);
        existant.setMotDePasse("hache-existant");
        existant.setActif(false);
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(etudiantRepository.save(existant)).thenReturn(existant);

        Etudiant modifications = nouvelEtudiant();
        modifications.setNom("Gharbi");
        modifications.setMotDePasse("nouveau-en-clair");

        Etudiant resultat = etudiantService.modifierEtudiant(1L, modifications);

        assertThat(resultat.getNom()).isEqualTo("Gharbi");
        assertThat(resultat.getMotDePasse()).isEqualTo("hache-existant");
        assertThat(resultat.isActif()).isFalse();
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void accepteUneModificationSansMotDePasse() {
        Etudiant existant = nouvelEtudiant();
        existant.setMotDePasse("hache-existant");
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(etudiantRepository.save(existant)).thenReturn(existant);

        Etudiant modifications = nouvelEtudiant();
        modifications.setMotDePasse(null);

        assertThat(etudiantService.modifierEtudiant(1L, modifications).getMotDePasse())
                .isEqualTo("hache-existant");
    }

    @Test
    void refuseDeDesactiverUnEtudiantAvecUnStageOuvert() {
        Etudiant etudiant = nouvelEtudiant();
        when(etudiantRepository.findWithLockById(1L)).thenReturn(Optional.of(etudiant));
        when(stageRepository.existsByEtudiantIdAndStatut(1L, StatutStage.EN_ATTENTE)).thenReturn(false);
        when(stageRepository.existsByEtudiantIdAndStatut(1L, StatutStage.EN_COURS)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> etudiantService.desactiverEtudiant(1L));
        assertThat(etudiant.isActif()).isTrue();
        verify(etudiantRepository, never()).save(any());
    }

    @Test
    void desactiveUnEtudiantSansStageOuvertEnConservantSonHistorique() {
        Etudiant etudiant = nouvelEtudiant();
        when(etudiantRepository.findWithLockById(1L)).thenReturn(Optional.of(etudiant));

        etudiantService.desactiverEtudiant(1L);

        assertThat(etudiant.isActif()).isFalse();
        verify(etudiantRepository).save(etudiant);
        verify(etudiantRepository, never()).delete(any());
    }

    @Test
    void supprimeUnEtudiantSansStage() {
        Etudiant etudiant = nouvelEtudiant();
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(stageRepository.existsByEtudiantId(1L)).thenReturn(false);

        etudiantService.supprimerEtudiant(1L);

        verify(etudiantRepository).delete(etudiant);
    }

    // ===== Entrées =====

    @Test
    void refuseLesIdentifiantsInvalidesSansToucherLaBase() {
        assertThrows(RegleMetierException.class, () -> etudiantService.consulterEtudiant(null));
        assertThrows(RegleMetierException.class, () -> etudiantService.consulterEtudiant(0L));
        assertThrows(RegleMetierException.class, () -> etudiantService.consulterEtudiant(-3L));
        verifyNoInteractions(etudiantRepository);
    }

    @Test
    void refuseUneListeParEnseignantSansIdentifiant() {
        assertThrows(RegleMetierException.class,
                () -> etudiantService.listerEtudiantsParEnseignant(null, 0, 10));
        verifyNoInteractions(etudiantRepository);
    }

    @Test
    void refuseUnePaginationIncorrecte() {
        assertThrows(RegleMetierException.class, () -> etudiantService.listerEtudiants(-1, 10));
        assertThrows(RegleMetierException.class, () -> etudiantService.listerEtudiants(0, 0));
        verifyNoInteractions(etudiantRepository);
    }

    @Test
    void refuseUneSpecialiteNulle() {
        assertThrows(RegleMetierException.class,
                () -> etudiantService.listerEtudiantsParSpecialite(null, 0, 10));
        assertThrows(RegleMetierException.class,
                () -> etudiantService.listerEtudiantsParNiveau("  ", 0, 10));
        verifyNoInteractions(etudiantRepository);
    }

    @Test
    void enseignantInexistantLeveUneErreurEtEnseignantSansEtudiantDonneUnePageVide() {
        when(enseignantRepository.existsById(5L)).thenReturn(false);
        when(enseignantRepository.existsById(6L)).thenReturn(true);
        when(etudiantRepository.findDistinctByStages_Enseignant_Id(eq(6L), any(Pageable.class)))
                .thenReturn(Page.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> etudiantService.listerEtudiantsParEnseignant(5L, 0, 10));
        assertThat(etudiantService.listerEtudiantsParEnseignant(6L, 0, 10)).isEmpty();
    }
}
