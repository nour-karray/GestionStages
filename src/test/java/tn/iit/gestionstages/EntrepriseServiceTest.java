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

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.impl.EntrepriseServiceImpl;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private StageRepository stageRepository;

    private EntrepriseServiceImpl entrepriseService;

    @BeforeEach
    void preparer() {
        entrepriseService = new EntrepriseServiceImpl(entrepriseRepository, stageRepository, VALIDATOR);
    }

    @Test
    void creeUneEntrepriseValideEnNettoyantLesEspaces() {
        Entreprise entreprise = new Entreprise("  Acme  ", " Sfax ", "contact@acme.tn", "   ", "IT");
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise resultat = entrepriseService.ajouterEntreprise(entreprise);

        assertThat(resultat.getRaisonSociale()).isEqualTo("Acme");
        assertThat(resultat.getAdresse()).isEqualTo("Sfax");
        assertThat(resultat.getTelephone()).isNull();
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void refuseUneRaisonSocialeVideOuUnEmailInvalide() {
        Entreprise sansNom = new Entreprise(" ", null, null, null, null);
        Entreprise emailInvalide = new Entreprise("Acme", null, "pas-un-email", null, null);

        assertThatThrownBy(() -> entrepriseService.ajouterEntreprise(sansNom))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("raisonSociale");
        assertThatThrownBy(() -> entrepriseService.ajouterEntreprise(emailInvalide))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("email");
        verify(entrepriseRepository, never()).save(any());
    }

    @Test
    void modifieUneEntrepriseExistante() {
        Entreprise existante = Donnees.entreprise(1L);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(entrepriseRepository.save(existante)).thenReturn(existante);

        Entreprise resultat = entrepriseService.modifierEntreprise(1L,
                new Entreprise("Nouvelle Acme", "Tunis", "info@acme.tn", "71000000", "Services"));

        assertThat(resultat.getId()).isEqualTo(1L);
        assertThat(resultat.getRaisonSociale()).isEqualTo("Nouvelle Acme");
        assertThat(resultat.getSecteurActivite()).isEqualTo("Services");
    }

    @Test
    void refuseDeSupprimerUneEntrepriseReferenceeParUnStage() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(Donnees.entreprise(1L)));
        when(stageRepository.existsByEntrepriseId(1L)).thenReturn(true);

        assertThatThrownBy(() -> entrepriseService.supprimerEntreprise(1L))
                .isInstanceOf(RegleMetierException.class);
        verify(entrepriseRepository, never()).delete(any());
    }

    @Test
    void supprimeUneEntrepriseSansStage() {
        Entreprise entreprise = Donnees.entreprise(1L);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(stageRepository.existsByEntrepriseId(1L)).thenReturn(false);

        entrepriseService.supprimerEntreprise(1L);

        verify(entrepriseRepository).delete(entreprise);
    }

    @Test
    void consultationInexistanteEtEntreesInvalides() {
        when(entrepriseRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> entrepriseService.consulterEntreprise(7L))
                .isInstanceOf(RessourceIntrouvableException.class);
        assertThatThrownBy(() -> entrepriseService.consulterEntreprise(null))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> entrepriseService.listerEntreprises(-1, 10))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> entrepriseService.listerEntreprisesParSecteurActivite(null, 0, 10))
                .isInstanceOf(RegleMetierException.class);
        verifyNoInteractions(stageRepository);
    }
}
