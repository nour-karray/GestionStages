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
import tn.iit.gestionstages.model.StatutReunion;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Tests des pages Thymeleaf de l'enseignant. Chaque test est annulé à la fin (@Transactional).
 */
@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
@Transactional
class PagesEnseignantTest {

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
    private ObservationService observationService;

    private Enseignant encadrant;
    private Enseignant autre;
    private Etudiant etudiant;
    private Stage stage;
    private String adresse;

    @BeforeEach
    void preparer() {
        encadrant = enseignantService.ajouterEnseignant(
                new Enseignant("Encadrant", "Paul", "paul-ens@iit.tn", MOT_DE_PASSE, null, "Info", null));
        autre = enseignantService.ajouterEnseignant(
                new Enseignant("Autre", "Anne", "anne-ens@iit.tn", MOT_DE_PASSE, null, "Info", null));
        etudiant = etudiantService.ajouterEtudiant(
                new Etudiant("Stagiaire", "Sara", "sara-ens@iit.tn", MOT_DE_PASSE, "SE-1", "GL", "3A", null));
        Entreprise entreprise = entrepriseService.ajouterEntreprise(new Entreprise("Societe", null, null, null, null));
        stage = stageService.ajouterStage(new Stage("Sujet suivi", null, LocalDate.now(), LocalDate.now().plusMonths(2),
                TypeStage.PFE, null, null), etudiant.getId(), entreprise.getId());
        stageService.affecterEnseignant(stage.getId(), encadrant.getId());
        stageService.demarrerStage(stage.getId());
        adresse = "/web/enseignant/stages/" + stage.getId();
    }

    @Test
    void afficheSeulementSesEtudiantsStagesEtReunions() throws Exception {
        reunionService.planifierReunion(new Reunion("Point hebdo", LocalDateTime.now().plusDays(1), null, null),
                stage.getId(), encadrant.getId());
        soumettre(ajouterEtape("Cahier"));
        page("/web/enseignant").andExpect(contient("Espace Enseignant", "Cahier", "Point hebdo"));
        page("/web/enseignant/etudiants").andExpect(contient("Sara Stagiaire", "SE-1"));
        page("/web/enseignant/stages").andExpect(contient("Sujet suivi"));
        page("/web/enseignant/stages?statut=TERMINE").andExpect(contient("Aucun stage trouvé."));
        page("/web/enseignant/reunions").andExpect(contient("Point hebdo", "Planifiée"));

        ouvrir("/web/enseignant", autre).andExpect(contient("Aucune étape en attente.", "Aucune réunion prévue."));
        ouvrir("/web/enseignant/etudiants", autre).andExpect(contient("Aucun étudiant ne vous est affecté."));
        ouvrir("/web/enseignant/stages", autre).andExpect(contient("Aucun stage trouvé."));
        ouvrir("/web/enseignant/reunions", autre).andExpect(contient("Aucune réunion."));
    }

    @Test
    void refuseLeStageDUnAutreEncadrant() throws Exception {
        Etape etape = soumettre(ajouterEtape("Privee"));
        Reunion reunion = reunionService.planifierReunion(
                new Reunion("Privee", LocalDateTime.now().plusDays(1), null, null), stage.getId(), encadrant.getId());
        String etapes = "/web/enseignant/etapes/" + etape.getId();
        String reunions = "/web/enseignant/reunions/" + reunion.getId();
        for (String a : new String[] {adresse, adresse + "/observation", adresse + "/etapes/nouvelle",
                adresse + "/reunions/nouvelle", etapes + "/modification", etapes + "/correction",
                reunions + "/modification", reunions + "/compte-rendu"}) {
            ouvrir(a, autre).andExpect(status().isForbidden()).andExpect(contient("Se déconnecter"));
        }
        envoyer(autre, etapes + "/validation").andExpect(status().isForbidden());
        envoyer(autre, etapes + "/correction", "commentaire", "x").andExpect(status().isForbidden());
        envoyer(autre, reunions + "/annulation").andExpect(status().isForbidden());
        envoyer(autre, reunions + "/compte-rendu", "compteRendu", "x").andExpect(status().isForbidden());
        envoyer(autre, adresse + "/observation", "commentaire", "x").andExpect(status().isForbidden());
        envoyer(autre, adresse + "/etapes/nouvelle", "titre", "x").andExpect(status().isForbidden());
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_ATTENTE);
        assertThat(reunion.getStatut()).isEqualTo(StatutReunion.PLANIFIEE);
    }

    @Test
    void ajouteModifieValideEtFaitCorrigerUneEtape() throws Exception {
        envoyer(encadrant, adresse + "/etapes/nouvelle", "titre", "Conception", "dateEcheance", LocalDate.now().plusDays(9).toString())
                .andExpect(redirectedUrl(adresse)).andExpect(flash().attribute("succes", "Étape ajoutée"));
        Etape etape = etapeService.listerEtapesParStage(stage.getId(), encadrant.getId(), 0, 10).getContent().get(0);
        String a = "/web/enseignant/etapes/" + etape.getId();
        page(a + "/modification").andExpect(contient("Modifier une étape", "value=\"Conception\"",
                "value=\"" + etape.getDateEcheance() + "\""));
        envoyer(encadrant, a + "/modification", "titre", "Conception UML").andExpect(redirectedUrl(adresse));
        assertThat(etape.getTitre()).isEqualTo("Conception UML");

        // Pas encore soumise : le bouton est absent et le service refuse
        page(adresse).andExpect(content().string(not(containsString(">Valider<"))));
        envoyer(encadrant, a + "/validation").andExpect(flash().attributeExists("erreur"));

        soumettre(etape);
        page(adresse).andExpect(contient(">Valider<", "Demander une correction"));
        envoyer(encadrant, a + "/correction", "commentaire", " ").andExpect(status().isOk())
                .andExpect(contient("Ce champ <span>est obligatoire"));
        envoyer(encadrant, a + "/correction", "commentaire", "Diagramme incomplet", "recommandation", "Relire le cours")
                .andExpect(redirectedUrl(adresse));
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.A_CORRIGER);
        page(adresse).andExpect(contient("Diagramme incomplet", "Relire le cours", "À corriger"));

        soumettre(etape);
        envoyer(encadrant, a + "/validation").andExpect(flash().attribute("succes", "Étape validée"));
        page(adresse).andExpect(contient("Validée le", "100 %"));
    }

    @Test
    void planifieModifieEtClotUneReunion() throws Exception {
        String futur = LocalDate.now().plusDays(3) + "T10:30";
        envoyer(encadrant, adresse + "/reunions/nouvelle", "objet", "Revue", "dateHeure", futur, "lieu", "Salle 2")
                .andExpect(redirectedUrl(adresse));
        Reunion reunion = reunionService.listerReunionsParStage(stage.getId(), encadrant.getId(), null, 0, 10)
                .getContent().get(0);
        String a = "/web/enseignant/reunions/" + reunion.getId();
        page(a + "/modification").andExpect(contient("Modifier une réunion", "value=\"" + futur, "value=\"Salle 2\""));
        envoyer(encadrant, a + "/modification", "objet", "Revue 2", "dateHeure", futur).andExpect(redirectedUrl(adresse));
        assertThat(reunion.getObjet()).isEqualTo("Revue 2");

        envoyer(encadrant, a + "/compte-rendu").andExpect(contient("Ce champ <span>est obligatoire"));
        envoyer(encadrant, a + "/compte-rendu", "compteRendu", "Tout avance bien").andExpect(redirectedUrl(adresse));
        page(adresse).andExpect(contient("Tout avance bien", "Réalisée"));
        // Une réunion réalisée ne s'annule plus
        envoyer(encadrant, a + "/annulation").andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void refuseLesDatesInvalides() throws Exception {
        envoyer(encadrant, adresse + "/reunions/nouvelle", "objet", "Passee", "dateHeure", "2020-01-01T10:00")
                .andExpect(status().isOk()).andExpect(contient("dans le futur", "value=\"Passee\""));
        envoyer(encadrant, adresse + "/etapes/nouvelle", "titre", "Trop tard", "dateEcheance", "2090-01-01")
                .andExpect(status().isOk()).andExpect(contient("alert alert-danger", "value=\"Trop tard\""));
        envoyer(encadrant, adresse + "/reunions/nouvelle", "objet", "x", "dateHeure", "abc").andExpect(status().isBadRequest());
        envoyer(encadrant, adresse + "/etapes/nouvelle", "titre", "x", "dateEcheance", "abc").andExpect(status().isBadRequest());
    }

    @Test
    void ajouteUneObservationSurUneEtape() throws Exception {
        Etape etape = ajouterEtape("Realisation");
        page(adresse + "/observation").andExpect(contient("Tout le stage", "Realisation"));
        envoyer(encadrant, adresse + "/observation", "commentaire", "Bon travail", "etapeId", etape.getId().toString())
                .andExpect(redirectedUrl(adresse));
        envoyer(encadrant, adresse + "/observation", "commentaire", "Avis general", "etapeId", "")
                .andExpect(redirectedUrl(adresse));
        assertThat(observationService.listerObservationsParStage(stage.getId(), encadrant.getId(), 0, 10)).hasSize(2);
        page(adresse).andExpect(contient("Bon travail", "étape « Realisation »", "Avis general"));
    }

    @Test
    void neProposePlusDActionSurUnStageClos() throws Exception {
        ajouterEtape("Finale");
        stageService.terminerStage(stage.getId());
        page(adresse).andExpect(contient("Ce stage est clos", "Finale"))
                .andExpect(content().string(not(containsString("Ajouter une"))))
                .andExpect(content().string(not(containsString(">Modifier<"))));
        envoyer(encadrant, adresse + "/observation", "commentaire", "Trop tard").andExpect(status().isOk())
                .andExpect(contient("alert alert-danger"));
    }

    // ===== Outils =====

    private Etape ajouterEtape(String titre) {
        return etapeService.ajouterEtape(new Etape(titre, null, null, null), stage.getId(), encadrant.getId());
    }

    // L'étudiant commence l'étape puis la soumet
    private Etape soumettre(Etape etape) {
        etapeService.commencerEtape(etape.getId(), etudiant.getId());
        return etapeService.soumettreEtape(etape.getId(), etudiant.getId());
    }

    private ResultActions ouvrir(String adresse, Enseignant enseignant) throws Exception {
        return mvc.perform(get(adresse).with(user(new CompteUtilisateur(enseignant))));
    }

    private ResultActions page(String adresse) throws Exception {
        return ouvrir(adresse, encadrant).andExpect(status().isOk());
    }

    // champs : nom, valeur, nom, valeur...
    private ResultActions envoyer(Enseignant enseignant, String adresse, String... champs) throws Exception {
        var requete = post(adresse).with(user(new CompteUtilisateur(enseignant))).with(csrf());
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
