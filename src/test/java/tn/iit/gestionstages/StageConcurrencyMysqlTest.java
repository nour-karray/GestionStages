package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StageService;

/** Vérifie le verrou MySQL sur l'étudiant, avec deux transactions indépendantes. */
@Tag("mysql")
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class StageConcurrencyMysqlTest {

    @Container
    private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("gestion_stages_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void proprietes(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        // La base est vide et le conteneur est éphémère : update crée le schéma sans
        // tenter de supprimer des tables absentes au démarrage.
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
        registry.add("spring.jpa.properties.hibernate.jdbc.time_zone", () -> "Africa/Tunis");
    }

    @Autowired
    private StageService stageService;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @BeforeEach
    void preparerDonnees() {
        stageRepository.deleteAll();
        enseignantRepository.deleteAll();
        entrepriseRepository.deleteAll();
        etudiantRepository.deleteAll();

        Etudiant etudiant = etudiantRepository.save(new Etudiant("Etudiant", "Concurrent", "concurrent@test.tn",
                "hash", "MC-001", "Informatique", "3A", null));
        Enseignant enseignant1 = enseignantRepository.save(new Enseignant("Enseignant", "Un", "un@test.tn",
                "hash", "MA", "Informatique", null));
        Enseignant enseignant2 = enseignantRepository.save(new Enseignant("Enseignant", "Deux", "deux@test.tn",
                "hash", "MA", "Informatique", null));
        Entreprise entreprise = entrepriseRepository.save(new Entreprise("Entreprise test", "Sfax",
                "entreprise@test.tn", null, "IT"));

        stageRepository.save(new Stage("Stage un", null, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 1),
                TypeStage.PFE, etudiant, entreprise));
        Stage stage2 = new Stage("Stage deux", null, LocalDate.of(2027, 4, 1), LocalDate.of(2027, 6, 1),
                TypeStage.PFE, etudiant, entreprise);
        stage2.setEnseignant(enseignant2);
        Stage stage1 = stageRepository.findAll().get(0);
        stage1.setEnseignant(enseignant1);
        stageRepository.saveAll(List.of(stage1, stage2));
    }

    @Test
    void unSeulStageDemarreQuandDeuxDemandesSontSimultanees() throws Exception {
        List<Stage> stages = stageRepository.findAll();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch depart = new CountDownLatch(1);
        CountDownLatch prets = new CountDownLatch(2);
        try {
            Future<ResultatDemarrage> premier = pool.submit(() -> demarrer(stages.get(0).getId(), depart, prets));
            Future<ResultatDemarrage> second = pool.submit(() -> demarrer(stages.get(1).getId(), depart, prets));
            assertThat(prets.await(10, TimeUnit.SECONDS)).isTrue();
            depart.countDown();

            ResultatDemarrage resultat1 = premier.get(20, TimeUnit.SECONDS);
            ResultatDemarrage resultat2 = second.get(20, TimeUnit.SECONDS);
            assertThat(resultat1.succes).isNotEqualTo(resultat2.succes);
            ResultatDemarrage refuse = resultat1.succes ? resultat2 : resultat1;
            assertThat(refuse.message).isEqualTo("Cet étudiant a déjà un stage en cours");

            List<Stage> apres = stageRepository.findAll();
            assertThat(apres.stream().filter(stage -> stage.getStatut() == StatutStage.EN_COURS)).hasSize(1);
            assertThat(apres.stream().filter(stage -> stage.getStatut() == StatutStage.EN_ATTENTE)).hasSize(1);
        } finally {
            pool.shutdown();
            assertThat(pool.awaitTermination(10, TimeUnit.SECONDS)).isTrue();
        }
    }

    private ResultatDemarrage demarrer(Long stageId, CountDownLatch depart, CountDownLatch prets)
            throws InterruptedException {
        prets.countDown();
        if (!depart.await(10, TimeUnit.SECONDS)) {
            throw new AssertionError("Le départ concurrent n'a pas été déclenché");
        }
        try {
            stageService.demarrerStage(stageId);
            return new ResultatDemarrage(true, null);
        } catch (RegleMetierException e) {
            return new ResultatDemarrage(false, e.getMessage());
        }
    }

    private static final class ResultatDemarrage {
        private final boolean succes;
        private final String message;

        private ResultatDemarrage(boolean succes, String message) {
            this.succes = succes;
            this.message = message;
        }
    }
}
