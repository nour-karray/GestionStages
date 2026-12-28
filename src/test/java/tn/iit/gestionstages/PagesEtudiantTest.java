package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Reunion;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutEtape;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.securite.CompteUtilisateur;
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
 * Tests des pages Thymeleaf de l'étudiant. Chaque test est annulé à la fin (@Transactional).
 */
@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
@Transactional
class PagesEtudiantTest {

    private static final String MOT_DE_PASSE = "secret123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private EtudiantService etudiantService;
    @Autowired
    private EnseignantService enseignantService;
    @Autowired
    private EntrepriseService entrepriseService;
    @Autowired
    private StageService stageService;
    @Autowired
    private EtapeService etapeService;
    @Autowired
    private ReunionService reunionService;
    @Autowired
    private AvancementService avancementService;
    @Autowired
    private LivrableService livrableService;
    @Autowired
    private ObservationService observationService;

    private Enseignant encadrant;
    private Etudiant etudiant;
    private Etudiant autre;
    private Stage stage;
    private String adresse;

    @BeforeEach
    void preparer() {
        encadrant = enseignantService.ajouterEnseignant(
                new Enseignant("Encadrant", "Paul", "paul-etu@iit.tn", MOT_DE_PASSE, null, "Info", null));
        etudiant = etudiantService.ajouterEtudiant(
                new Etudiant("Stagiaire", "Sara", "sara-etu@iit.tn", MOT_DE_PASSE, "ET-1", "GL", "3A", null));
        autre = etudiantService.ajouterEtudiant(
                new Etudiant("Autre", "Omar", "omar-etu@iit.tn", MOT_DE_PASSE, "ET-2", "GL", "3A", null));
        Entreprise entreprise = entrepriseService.ajouterEntreprise(new Entreprise("Societe", null, null, null, null));
        stage = stageService.ajouterStage(new Stage("Sujet suivi", null, LocalDate.now(), LocalDate.now().plusMonths(2),
                TypeStage.PFE, null, null), etudiant.getId(), entreprise.getId());
        stageService.affecterEnseignant(stage.getId(), encadrant.getId());
        stageService.demarrerStage(stage.getId());
        adresse = "/web/etudiant/stages/" + stage.getId();
    }

    @Test
    void afficheSeulementSesStages() throws Exception {
        ajouterEtape("Cahier");
        reunionService.planifierReunion(new Reunion("Point hebdo", LocalDateTime.now().plusDays(1), "Salle 2", null),
                stage.getId(), encadrant.getId());
        observationService.ajouterObservation(stage.getId(), encadrant.getId(), null, "Bon debut", "Lire la norme");
        page("/web/etudiant").andExpect(contient("Espace Étudiant", "Sujet suivi", "Cahier", "Point hebdo", "Paul Encadrant"));
        page("/web/etudiant/stages").andExpect(contient("Sujet suivi", "Societe"));
        page(adresse).andExpect(contient("Cahier", "Point hebdo", "Salle 2", "Bon debut", "Lire la norme"));

        ouvrir("/web/etudiant", autre).andExpect(contient("aucun stage en cours"));
        ouvrir("/web/etudiant/stages", autre).andExpect(contient("aucun stage."));
    }

    @Test
    void refuseLeStageDUnAutreEtudiant() throws Exception {
        Etape etape = ajouterEtape("Privee");
        for (String a : new String[] {adresse, adresse + "/avancement", adresse + "/livrable"}) {
            ouvrir(a, autre).andExpect(status().isForbidden()).andExpect(contient("Se déconnecter"));
        }
        envoyer(autre, "/web/etudiant/etapes/" + etape.getId() + "/debut").andExpect(status().isForbidden());
        envoyer(autre, "/web/etudiant/etapes/" + etape.getId() + "/soumission").andExpect(status().isForbidden());
        envoyer(autre, adresse + "/avancement", "description", "x", "pourcentage", "10").andExpect(status().isForbidden());
        envoyer(autre, adresse + "/livrable", "titre", "x", "description", "x").andExpect(status().isForbidden());
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.A_FAIRE);
    }

    @Test
    void commenceSoumetEtReprendUneEtape() throws Exception {
        Etape etape = ajouterEtape("Conception");
        String a = "/web/etudiant/etapes/" + etape.getId();
        page(adresse).andExpect(contient(">Commencer<"));
        // On ne soumet pas une étape qui n'est pas commencée
        envoyer(etudiant, a + "/soumission").andExpect(redirectedUrl(adresse)).andExpect(flash().attributeExists("erreur"));
        envoyer(etudiant, a + "/debut").andExpect(redirectedUrl(adresse)).andExpect(flash().attributeExists("succes"));
        page(adresse).andExpect(contient("Soumettre à l'encadrant"));
        envoyer(etudiant, a + "/soumission").andExpect(flash().attributeExists("succes"));
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_ATTENTE);
        page(adresse).andExpect(content().string(not(containsString("Soumettre à"))));

        etapeService.demanderCorrection(etape.getId(), encadrant.getId(), "Incomplet", null);
        page(adresse).andExpect(contient(">Reprendre<", "Incomplet"));
        envoyer(etudiant, a + "/debut");
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_COURS);
    }

    @Test
    void declareSonAvancement() throws Exception {
        page(adresse + "/avancement").andExpect(contient("avancement actuel : 0 %"));
        envoyer(etudiant, adresse + "/avancement", "pourcentage", "120", "description", "Trop")
                .andExpect(status().isOk()).andExpect(contient("Ce champ <span>doit", "value=\"120\""));
        envoyer(etudiant, adresse + "/avancement").andExpect(contient("Ce champ <span>est obligatoire"));
        envoyer(etudiant, adresse + "/avancement", "pourcentage", "abc", "description", "x").andExpect(status().isBadRequest());
        envoyer(etudiant, adresse + "/avancement", "pourcentage", "45", "description", "Maquettes finies")
                .andExpect(redirectedUrl(adresse)).andExpect(flash().attribute("succes", "Avancement déclaré"));
        assertThat(avancementService.consulterAvancementActuel(stage.getId(), etudiant.getId())).isEqualTo(45);
        page(adresse).andExpect(contient("45 %", "Maquettes finies"));
    }

    @Test
    void deposeUnLivrable() throws Exception {
        Etape etape = ajouterEtape("Rapport");
        page(adresse + "/livrable").andExpect(contient("Tout le stage", "Rapport"));
        envoyer(etudiant, adresse + "/livrable", "titre", "Vide").andExpect(status().isOk())
                .andExpect(contient("alert alert-danger", "value=\"Vide\""));
        envoyer(etudiant, adresse + "/livrable", "titre", "Piege", "lien", "javascript:alert(1)")
                .andExpect(status().isOk()).andExpect(contient("alert alert-danger"));
        envoyer(etudiant, adresse + "/livrable", "titre", "Rapport v1", "lien", "https://exemple.tn/rapport",
                "etapeId", etape.getId().toString()).andExpect(redirectedUrl(adresse));
        assertThat(livrableService.listerLivrablesParStage(stage.getId(), etudiant.getId(), 0, 10)).hasSize(1);
        page(adresse).andExpect(contient("Rapport v1", "href=\"https://exemple.tn/rapport\"", "étape « Rapport »"));
    }

    @Test
    void neProposePlusDActionSurUnStageClos() throws Exception {
        ajouterEtape("Finale");
        stageService.terminerStage(stage.getId());
        page(adresse).andExpect(contient("Ce stage est clos", "Finale"))
                .andExpect(content().string(not(containsString(">Commencer<"))))
                .andExpect(content().string(not(containsString("Déposer un livrable"))));
        envoyer(etudiant, adresse + "/avancement", "pourcentage", "50", "description", "Trop tard")
                .andExpect(status().isOk()).andExpect(contient("alert alert-danger"));
    }

    // ===== Outils =====

    private Etape ajouterEtape(String titre) {
        return etapeService.ajouterEtape(new Etape(titre, null, null, null), stage.getId(), encadrant.getId());
    }

    private ResultActions ouvrir(String adresse, Etudiant connecte) throws Exception {
        return mvc.perform(get(adresse).with(user(new CompteUtilisateur(connecte))));
    }

    private ResultActions page(String adresse) throws Exception {
        return ouvrir(adresse, etudiant).andExpect(status().isOk());
    }

    // champs : nom, valeur, nom, valeur...
    private ResultActions envoyer(Etudiant connecte, String adresse, String... champs) throws Exception {
        var requete = post(adresse).with(user(new CompteUtilisateur(connecte))).with(csrf());
        for (int i = 0; i < champs.length; i += 2) {
            requete.param(champs[i], champs[i + 1]);
        }
        return mvc.perform(requete);
    }

    private ResultMatcher contient(String... textes) {
        return resultat -> {
            for (String texte : textes) {
                content().string(containsString(texte)).match(resultat);
            }
        };
    }
}
