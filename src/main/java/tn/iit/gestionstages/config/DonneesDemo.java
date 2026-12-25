package tn.iit.gestionstages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Livrable;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Jeu de données fictif pour la démonstration, chargé uniquement avec le profil "demo".
 * Passe par les services : les règles métier s'appliquent aussi à ces données.
 */
@Component
@Profile("demo")
@Order(2)
public class DonneesDemo implements CommandLineRunner {

    // Mot de passe commun aux comptes fictifs, à ne jamais utiliser hors démonstration
    private static final String MOT_DE_PASSE = "0000";
    // Les services exigent 8 caractères : ce mot de passe provisoire est remplacé juste après la création
    private static final String MOT_DE_PASSE_PROVISOIRE = "provisoire-demo";
    private static final String EMAIL_ADMIN = "admin@gmail.com";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;
    private final ObservationService observationService;

    public DonneesDemo(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                       EtudiantService etudiantService, EnseignantService enseignantService,
                       EntrepriseService entrepriseService, StageService stageService, EtapeService etapeService,
                       ReunionService reunionService, AvancementService avancementService,
                       LivrableService livrableService, ObservationService observationService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.reunionService = reunionService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
        this.observationService = observationService;
    }

    // Une seule transaction : le jeu est chargé en entier ou pas du tout
    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.existsByEmailIgnoreCase(EMAIL_ADMIN)) {
            return;
        }
        Enseignant ahmed = enseignantService.ajouterEnseignant(new Enseignant("Trabelsi", "Ahmed",
                "enseignant@gmail.com", MOT_DE_PASSE_PROVISOIRE, "Maître assistant", "Informatique", null));
        Enseignant leila = enseignantService.ajouterEnseignant(new Enseignant("Mansour", "Leila",
                "leila.mansour@demo.tn", MOT_DE_PASSE_PROVISOIRE, "Professeur", "Réseaux", null));
        Etudiant sami = etudiantService.ajouterEtudiant(new Etudiant("Ben Ali", "Sami",
                "etudiant@gmail.com", MOT_DE_PASSE_PROVISOIRE, "GL2026-001", "Génie logiciel", "3e année", null));
        Etudiant ines = etudiantService.ajouterEtudiant(new Etudiant("Gharbi", "Ines",
                "ines.gharbi@demo.tn", MOT_DE_PASSE_PROVISOIRE, "GL2026-002", "Génie logiciel", "3e année", null));
        Etudiant youssef = etudiantService.ajouterEtudiant(new Etudiant("Jaziri", "Youssef",
                "youssef.jaziri@demo.tn", MOT_DE_PASSE_PROVISOIRE, "RT2026-014", "Réseaux et télécoms", "2e année", null));
        for (Utilisateur compte : List.of(ahmed, leila, sami, ines, youssef)) {
            compte.setMotDePasse(passwordEncoder.encode(MOT_DE_PASSE));
            utilisateurRepository.save(compte);
        }
        Entreprise nova = entrepriseService.ajouterEntreprise(new Entreprise("Nova Logiciels (fictive)",
                "Route de Tunis, Sfax", "contact@nova.example", null, "Édition de logiciels"));
        Entreprise medina = entrepriseService.ajouterEntreprise(new Entreprise("Medina Réseaux (fictive)",
                "Avenue de la Liberté, Tunis", "rh@medina.example", null, "Télécommunications"));

        LocalDate debut = LocalDate.now().minusDays(30);
        LocalDate fin = LocalDate.now().plusDays(90);

        // Stage en cours, avec un suivi complet
        Stage stage = stageService.ajouterStage(new Stage("Plateforme de réservation de salles",
                "Conception et réalisation d'une application web Spring Boot.", debut, fin, TypeStage.PFE,
                null, null), sami.getId(), nova.getId());
        stageService.affecterEnseignant(stage.getId(), ahmed.getId());
        stageService.demarrerStage(stage.getId());

        Etape cahier = ajouterEtape(stage, ahmed, "Cahier des charges", "Acteurs, besoins et contraintes.",
                debut.plusDays(15));
        Etape conception = ajouterEtape(stage, ahmed, "Conception UML", "Diagrammes de classes et de séquence.",
                debut.plusDays(35));
        ajouterEtape(stage, ahmed, "Réalisation", "Développement et tests.", debut.plusDays(85));
        ajouterEtape(stage, ahmed, "Rapport final", null, fin.minusDays(5));

        etapeService.commencerEtape(cahier.getId(), sami.getId());
        etapeService.soumettreEtape(cahier.getId(), sami.getId());
        etapeService.validerEtape(cahier.getId(), ahmed.getId());
        etapeService.commencerEtape(conception.getId(), sami.getId());
        etapeService.soumettreEtape(conception.getId(), sami.getId());

        avancementService.declarerAvancement(stage.getId(), sami.getId(), "Cahier des charges rédigé et validé.", 20);
        avancementService.declarerAvancement(stage.getId(), sami.getId(),
                "Diagrammes UML terminés, en attente de relecture.", 35);
        livrableService.deposerLivrable(new Livrable("Cahier des charges v1", "Version relue par l'entreprise.",
                "https://example.com/cahier-des-charges.pdf", null, null), stage.getId(), sami.getId(), cahier.getId());
        observationService.ajouterObservation(stage.getId(), ahmed.getId(), cahier.getId(),
                "Besoins clairs et bien priorisés.", "Ajouter les exigences de sécurité dans la conception.");
        reunionService.planifierReunion(new Reunion("Revue de conception",
                LocalDateTime.now().plusDays(4).withHour(10).withMinute(0).withSecond(0).withNano(0),
                "Bureau B12", null), stage.getId(), ahmed.getId());

        // Stage affecté mais pas encore démarré, puis stage sans encadrant
        Stage attente = stageService.ajouterStage(new Stage("Application mobile de suivi des livraisons", null,
                debut.plusDays(40), fin, TypeStage.PFE, null, null), ines.getId(), nova.getId());
        stageService.affecterEnseignant(attente.getId(), leila.getId());
        stageService.ajouterStage(new Stage("Supervision d'un réseau local", null,
                debut.plusDays(45), fin, TypeStage.PERFECTIONNEMENT, null, null), youssef.getId(), medina.getId());

        utilisateurRepository.save(new Administrateur("Karim", "Salma", EMAIL_ADMIN,
                passwordEncoder.encode(MOT_DE_PASSE), "Responsable des stages"));
    }

    private Etape ajouterEtape(Stage stage, Enseignant encadrant, String titre, String description,
                               LocalDate echeance) {
        return etapeService.ajouterEtape(new Etape(titre, description, echeance, null), stage.getId(), encadrant.getId());
    }
}
