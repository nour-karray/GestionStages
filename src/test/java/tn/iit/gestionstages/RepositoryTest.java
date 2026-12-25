package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import tn.iit.gestionstages.model.Avancement;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Livrable;
import tn.iit.gestionstages.model.Observation;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;

// Le démarrage du contexte vérifie aussi toutes les méthodes dérivées des repositories
@DataJpaTest
class RepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EtapeRepository etapeRepository;
    @Autowired private ReunionRepository reunionRepository;
    @Autowired private AvancementRepository avancementRepository;
    @Autowired private LivrableRepository livrableRepository;
    @Autowired private ObservationRepository observationRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void enregistreEtRetrouveUnStage() {
        Etudiant etudiant = etudiantRepository.save(new Etudiant("Ben Ali", "Sami", "sami@iit.tn",
                "hache", "M001", "Informatique", "3A", null));
        Entreprise entreprise = entrepriseRepository.save(
                new Entreprise("Acme", "Sfax", "contact@acme.tn", null, "IT"));
        stageRepository.save(new Stage("Application web", null, LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 3, 1), TypeStage.PFE, etudiant, entreprise));

        assertTrue(etudiantRepository.existsByMatriculeIgnoreCase("m001"));
        assertEquals(1, stageRepository.findByEtudiant_NomContainingIgnoreCase("ben", PageRequest.of(0, 5))
                .getTotalElements());
        assertEquals(1, stageRepository.countByEnseignantIsNullAndStatut(StatutStage.EN_ATTENTE));
    }

    @Test
    void persisteHerediteJoinedEtAssociationsObligatoiresEtFacultatives() {
        Etudiant etudiant = etudiantRepository.saveAndFlush(new Etudiant("Etu", "Un", "etu@iit.tn", "hash",
                "M001", "Info", "3A", null));
        Enseignant enseignant = enseignantRepository.saveAndFlush(new Enseignant("Ens", "Un", "ens@iit.tn", "hash",
                "MA", "Info", null));
        Entreprise entreprise = entrepriseRepository.saveAndFlush(new Entreprise("Acme", "Sfax", "acme@tn.tn", null, "IT"));
        Stage sans = stageRepository.saveAndFlush(new Stage("Sans encadrant", null, Donnees.DEBUT, Donnees.FIN,
                TypeStage.PFE, etudiant, entreprise));
        Stage avec = new Stage("Avec encadrant", null, Donnees.DEBUT, Donnees.FIN, TypeStage.INITIATION, etudiant, entreprise);
        avec.setEnseignant(enseignant);
        avec = stageRepository.saveAndFlush(avec);
        entityManager.clear();
        assertThat(utilisateurRepository.findById(etudiant.getId())).isPresent().containsInstanceOf(Etudiant.class);
        assertThat(utilisateurRepository.findById(enseignant.getId())).isPresent().containsInstanceOf(Enseignant.class);
        assertThat(stageRepository.findById(sans.getId())).get().extracting(Stage::getEnseignant).isNull();
        assertThat(stageRepository.findById(avec.getId())).get().extracting(Stage::getEntreprise).isNotNull();
    }

    @Test
    void imposeUniciteGlobaleEmailEtMatricule() {
        etudiantRepository.saveAndFlush(new Etudiant("Etu", "Un", "unique@iit.tn", "hash", "M001", "Info", "3A", null));
        assertThrows(DataIntegrityViolationException.class, () -> enseignantRepository.saveAndFlush(
                new Enseignant("Ens", "Un", "unique@iit.tn", "hash", "MA", "Info", null)));
        assertThrows(DataIntegrityViolationException.class, () -> etudiantRepository.saveAndFlush(
                new Etudiant("Etu", "Deux", "autre@iit.tn", "hash", "M001", "Info", "3A", null)));
    }

    @Test
    void rechercheEtudiantSansDoublonEtInsensibleAuxCasses() {
        Etudiant etudiant = etudiantRepository.saveAndFlush(new Etudiant("Ben Ali", "Sami", "sami@iit.tn", "hash", "M001", "Info", "3A", null));
        Entreprise entreprise = entrepriseRepository.saveAndFlush(new Entreprise("Acme", "Sfax", "acme@tn.tn", null, "IT"));
        Enseignant enseignant = enseignantRepository.saveAndFlush(new Enseignant("Ens", "Un", "ens@iit.tn", "hash", "MA", "Info", null));
        Stage stage = new Stage("Sujet", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, etudiant, entreprise);
        stage.setEnseignant(enseignant); stageRepository.saveAndFlush(stage);
        assertThat(etudiantRepository.existsByMatriculeIgnoreCase("m001")).isTrue();
        assertThat(stageRepository.findByEtudiant_NomContainingIgnoreCase("BEN", PageRequest.of(0, 10)).getContent())
                .hasSize(1).extracting(Stage::getEtudiant).containsExactly(etudiant);
    }

    @Test
    void filtreStatutTypePaginationEtStagesSansEncadrant() {
        Etudiant e = etudiantRepository.saveAndFlush(new Etudiant("E", "Un", "e@iit.tn", "hash", "M1", "Info", "3A", null));
        Entreprise ent = entrepriseRepository.saveAndFlush(new Entreprise("Acme", "Sfax", "a@tn.tn", null, "IT"));
        Stage attente = stageRepository.saveAndFlush(new Stage("A", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, e, ent));
        Stage cours = new Stage("B", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, e, ent); cours.setStatut(StatutStage.EN_COURS); stageRepository.saveAndFlush(cours);
        assertThat(stageRepository.findByStatut(StatutStage.EN_ATTENTE, PageRequest.of(0, 1)).getTotalElements()).isEqualTo(1);
        assertThat(stageRepository.findByTypeStage(TypeStage.PFE, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(2);
        assertThat(stageRepository.countByEnseignantIsNullAndStatut(StatutStage.EN_ATTENTE)).isEqualTo(1);
        assertThat(attente.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
    }

    @Test
    void persisteSuiviEtVerifieOrdresDernierAvancementEtEtapesValidees() {
        Etudiant e = etudiantRepository.saveAndFlush(new Etudiant("E", "Un", "e@iit.tn", "hash", "M1", "Info", "3A", null));
        Enseignant ens = enseignantRepository.saveAndFlush(new Enseignant("Ens", "Un", "ens@iit.tn", "hash", "MA", "Info", null));
        Entreprise ent = entrepriseRepository.saveAndFlush(new Entreprise("Acme", "Sfax", "a@tn.tn", null, "IT"));
        Stage stage = new Stage("Sujet", null, Donnees.DEBUT, Donnees.FIN, TypeStage.PFE, e, ent); stage.setEnseignant(ens); stage.setStatut(StatutStage.EN_COURS); stage = stageRepository.saveAndFlush(stage);
        Etape validee = new Etape("V", null, Donnees.DEBUT, stage); validee.setStatut(StatutEtape.VALIDEE); validee.setValidePar(ens); validee.setDateValidation(LocalDateTime.now()); validee = etapeRepository.saveAndFlush(validee);
        Etape autre = etapeRepository.saveAndFlush(new Etape("A", null, Donnees.FIN, stage));
        reunionRepository.saveAndFlush(new Reunion("Deux", LocalDateTime.now().plusDays(2), null, stage));
        reunionRepository.saveAndFlush(new Reunion("Un", LocalDateTime.now().plusDays(1), null, stage));
        avancementRepository.saveAndFlush(new Avancement("Début", 10, stage));
        Avancement dernier = avancementRepository.saveAndFlush(new Avancement("Fin", 80, stage));
        livrableRepository.saveAndFlush(new Livrable("General", "desc", null, stage, null));
        livrableRepository.saveAndFlush(new Livrable("Etape", null, "https://example.org", stage, autre));
        observationRepository.saveAndFlush(new Observation("OK", null, stage, ens, validee));
        entityManager.clear();
        assertThat(reunionRepository.findByStage_IdOrderByDateHeureAscIdAsc(stage.getId(), PageRequest.of(0, 10)).getContent())
                .extracting(Reunion::getObjet).containsExactly("Un", "Deux");
        assertThat(avancementRepository.findFirstByStage_IdOrderByDateDeclarationDescIdDesc(stage.getId()))
                .get().extracting(Avancement::getPourcentage).isEqualTo(80);
        assertThat(livrableRepository.findByStage_IdOrderByDateDepotDescIdDesc(stage.getId(), PageRequest.of(0, 10))).hasSize(2);
        assertThat(etapeRepository.countByStage_IdAndStatut(stage.getId(), StatutEtape.VALIDEE)).isEqualTo(1);
    }
}
