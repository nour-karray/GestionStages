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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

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

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.securite.CompteUtilisateur;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

/**
 * Tests des pages Thymeleaf de l'administrateur. Chaque test est annulé à la fin (@Transactional).
 */
@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
@Transactional
class PagesAdminTest {

    private static final String MOT_DE_PASSE = "secret123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private EtudiantService etudiantService;
    @Autowired
    private EnseignantService enseignantService;
    @Autowired
    private EntrepriseService entrepriseService;
    @Autowired
    private StageService stageService;

    private CompteUtilisateur admin;

    @BeforeEach
    void preparer() {
        admin = new CompteUtilisateur(utilisateurRepository.save(
                new Administrateur("Admin", "Test", "pages-admin@iit.tn", "hash", null)));
    }

    // ===== Étudiants (les enseignants et les entreprises suivent le même modèle) =====

    @Test
    void ajouteChercheModifieEtSupprimeUnEtudiant() throws Exception {
        envoyer("/web/admin/etudiants", etudiant("nom", "Zied", "motDePasse", MOT_DE_PASSE))
                .andExpect(redirectedUrl("/web/admin/etudiants")).andExpect(flash().attribute("succes", "Étudiant ajouté"));
        Etudiant cree = etudiantRepository.findAll().stream().filter(e -> "Zied".equals(e.getNom())).findFirst().orElseThrow();

        page("/web/admin/etudiants?mc=zie").andExpect(contient("Zied", "M-77"));
        page("/web/admin/etudiants?mc=introuvable").andExpect(contient("Aucun étudiant trouvé."));
        page("/web/admin/etudiants/" + cree.getId())
                .andExpect(contient("Modifier un étudiant", "value=\"Zied\"", "value=\"M-77\""))
                .andExpect(content().string(not(containsString("motDePasse"))));

        envoyer("/web/admin/etudiants/" + cree.getId(), etudiant("nom", "Zouari"))
                .andExpect(flash().attribute("succes", "Étudiant modifié"));
        assertThat(cree.getNom()).isEqualTo("Zouari");

        envoyer("/web/admin/etudiants/" + cree.getId() + "/desactivation").andExpect(flash().attributeExists("succes"));
        assertThat(cree.isActif()).isFalse();
        envoyer("/web/admin/etudiants/" + cree.getId() + "/suppression").andExpect(flash().attributeExists("succes"));
        assertThat(etudiantRepository.findById(cree.getId())).isEmpty();
    }

    @Test
    void reafficheLeFormulaireAvecLesErreursEtLesValeursSaisies() throws Exception {
        envoyer("/web/admin/etudiants", etudiant("nom", " ", "email", "pas-un-email")).andExpect(status().isOk())
                .andExpect(contient("Ce champ <span>est obligatoire", "adresse email valide", "value=\"pas-un-email\"",
                        "value=\"M-77\"", "Ajouter un étudiant"));
        // Règle contrôlée par le service
        envoyer("/web/admin/etudiants", etudiant("motDePasse", "court"))
                .andExpect(contient("Le mot de passe doit contenir au moins 8 caractères"))
                .andExpect(content().string(not(containsString("court"))));
        envoyer("/web/admin/etudiants", etudiant("email", "pages-admin@iit.tn", "motDePasse", MOT_DE_PASSE))
                .andExpect(contient("Email déjà utilisé"));
    }

    @Test
    void decoupeLaListeEnPagesEnGardantLaRecherche() throws Exception {
        for (int i = 0; i < 12; i++) {
            entrepriseService.ajouterEntreprise(new Entreprise("Pagination <b>" + i, null, null, null, null));
        }
        page("/web/admin/entreprises?mc=pagination")
                .andExpect(contient("href=\"/web/admin/entreprises?mc=pagination&amp;page=1\"", "Pagination &lt;b&gt;"));
        page("/web/admin/entreprises?mc=pagination&page=1")
                .andExpect(contient("href=\"/web/admin/entreprises?mc=pagination&amp;page=0\""));
    }

    @Test
    void ajouteUnEnseignantEtUneEntreprise() throws Exception {
        page("/web/admin/enseignants/nouveau").andExpect(contient("Ajouter un enseignant"));
        envoyer("/web/admin/enseignants", "nom", "Prof", "prenom", "Un", "email", "prof-web@iit.tn", "motDePasse",
                MOT_DE_PASSE, "departement", "Info").andExpect(flash().attribute("succes", "Enseignant ajouté"));
        page("/web/admin/enseignants?mc=prof").andExpect(contient("prof-web@iit.tn"));

        page("/web/admin/entreprises/nouvelle").andExpect(contient("Ajouter une entreprise"));
        // L'email facultatif laissé vide ne bloque pas l'enregistrement
        envoyer("/web/admin/entreprises", "raisonSociale", "Société Web", "email", "")
                .andExpect(flash().attribute("succes", "Entreprise ajoutée"));
        page("/web/admin/entreprises?mc=web").andExpect(contient("Société Web"));
    }

    // ===== Stages =====

    @Test
    void suitUnStageDeLaCreationALaFin() throws Exception {
        Etudiant etudiant = creerEtudiant();
        Enseignant enseignant = creerEnseignant();
        Entreprise entreprise = creerEntreprise();
        page("/web/admin/stages/nouveau").andExpect(contient("Sara Stagiaire", "Entreprise Stage", "Choisir un type"));

        envoyer("/web/admin/stages", "sujet", "Sujet web", "dateDebut", LocalDate.now().toString(), "dateFin",
                LocalDate.now().plusMonths(3).toString(), "typeStage", "PFE", "etudiantId", etudiant.getId().toString(),
                "entrepriseId", entreprise.getId().toString()).andExpect(status().is3xxRedirection());
        Stage stage = stageRepository.findAll().stream().filter(s -> "Sujet web".equals(s.getSujet())).findFirst().orElseThrow();
        String adresse = "/web/admin/stages/" + stage.getId();

        page(adresse).andExpect(contient("Sujet web", "Affecter un encadrant", "Paul Encadrant"))
                .andExpect(content().string(not(containsString("Démarrer"))));
        page("/web/admin/stages?sansEncadrant=true").andExpect(contient("Sujet web", "À affecter"));

        envoyer(adresse + "/encadrant", "enseignantId", enseignant.getId().toString()).andExpect(redirectedUrl(adresse));
        assertThat(stage.getEnseignant().getId()).isEqualTo(enseignant.getId());
        page(adresse).andExpect(contient("Changer l&#39;encadrant", "Démarrer"));

        page(adresse + "/modification").andExpect(contient("value=\"" + LocalDate.now() + "\"", "selected=\"selected\""));
        envoyer(adresse + "/modification", "sujet", "Sujet corrigé", "dateDebut", LocalDate.now().toString(), "dateFin",
                LocalDate.now().plusMonths(4).toString(), "typeStage", "PFE", "entrepriseId", entreprise.getId().toString())
                .andExpect(redirectedUrl(adresse));
        assertThat(stage.getSujet()).isEqualTo("Sujet corrigé");

        envoyer(adresse + "/demarrage").andExpect(flash().attribute("succes", "Stage démarré"));
        page("/web/admin/stages?statut=EN_COURS").andExpect(contient("Sujet corrigé"));
        page("/web/admin/stages?mc=stagiaire&critere=nomEtudiant").andExpect(contient("Sujet corrigé"));
        page("/web/admin/stages?type=INITIATION").andExpect(contient("Aucun stage trouvé."));
        envoyer(adresse + "/fin").andExpect(flash().attribute("succes", "Stage terminé"));
        assertThat(stage.getStatut()).isEqualTo(StatutStage.TERMINE);
        page(adresse).andExpect(content().string(not(containsString("Annuler le stage"))));
        // Le service refuse, et le message revient à l'écran
        envoyer(adresse + "/annulation").andExpect(redirectedUrl(adresse)).andExpect(flash().attributeExists("erreur"));
        envoyer("/web/admin/etudiants/" + etudiant.getId() + "/suppression").andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void refuseUnFormulaireDeStageInvalide() throws Exception {
        envoyer("/web/admin/stages", "sujet", "Incomplet").andExpect(status().isOk())
                .andExpect(contient("Ce champ <span>est obligatoire</span>", "value=\"Incomplet\""));
        envoyer("/web/admin/stages", "sujet", "Date impossible", "dateDebut", "abc", "typeStage", "RIEN")
                .andExpect(status().isBadRequest()).andExpect(contient("valide", "Se déconnecter"));
        Entreprise entreprise = creerEntreprise();
        envoyer("/web/admin/stages", "sujet", "Dates inversees", "dateDebut", "2026-06-01", "dateFin", "2026-05-01",
                "typeStage", "PFE", "etudiantId", creerEtudiant().getId().toString(),
                "entrepriseId", entreprise.getId().toString())
                .andExpect(status().isOk()).andExpect(contient("alert alert-danger", "value=\"2026-06-01\""));
    }

    // ===== Statistiques et erreurs =====

    @Test
    void afficheLesStatistiques() throws Exception {
        stageService.ajouterStage(new Stage("Stat", null, LocalDate.now(), LocalDate.now().plusMonths(2), TypeStage.PFE,
                null, null), creerEtudiant().getId(), creerEntreprise().getId());
        page("/web/admin").andExpect(contient("Tableau de bord", "Stages par statut", "en attente sans encadrant"));
    }

    @Test
    void afficheUnePageDErreurLisible() throws Exception {
        for (String adresse : new String[] {"/web/admin/stages/999999", "/web/admin/etudiants/999999"}) {
            ouvrir(adresse).andExpect(status().isNotFound()).andExpect(contient("introuvable", "Se déconnecter"));
        }
        ouvrir("/web/admin/stages/abc").andExpect(status().isBadRequest()).andExpect(contient("pas valide"));
        ouvrir("/web/admin/etudiants?page=-1").andExpect(status().isBadRequest());
        ouvrir("/web/admin/stages?statut=RIEN").andExpect(status().isBadRequest());
    }

    // ===== Outils =====

    private ResultActions ouvrir(String adresse) throws Exception {
        return mvc.perform(get(adresse).with(user(admin)));
    }

    private ResultActions page(String adresse) throws Exception {
        return ouvrir(adresse).andExpect(status().isOk());
    }

    // champs : nom, valeur, nom, valeur...
    private ResultActions envoyer(String adresse, String... champs) throws Exception {
        var requete = post(adresse).with(user(admin)).with(csrf());
        for (int i = 0; i < champs.length; i += 2) {
            requete.param(champs[i], champs[i + 1]);
        }
        return mvc.perform(requete);
    }

    // Formulaire d'étudiant valide, dont on remplace certains champs
    private String[] etudiant(String... remplacements) {
        var champs = new LinkedHashMap<String, String>(Map.of("nom", "Nom", "prenom", "Prenom",
                "email", "etudiant-web@iit.tn", "matricule", "M-77", "specialite", "GL", "niveau", "3A"));
        for (int i = 0; i < remplacements.length; i += 2) {
            champs.put(remplacements[i], remplacements[i + 1]);
        }
        return champs.entrySet().stream().flatMap(e -> Stream.of(e.getKey(), e.getValue()))
                .toArray(String[]::new);
    }

    private ResultMatcher contient(String... textes) {
        return resultat -> {
            for (String texte : textes) {
                content().string(containsString(texte)).match(resultat);
            }
        };
    }

    private Etudiant creerEtudiant() {
        return etudiantService.ajouterEtudiant(new Etudiant("Stagiaire", "Sara", "sara-web@iit.tn", MOT_DE_PASSE,
                "SW-1", "GL", "3A", null));
    }

    private Enseignant creerEnseignant() {
        return enseignantService.ajouterEnseignant(new Enseignant("Encadrant", "Paul", "paul-web@iit.tn", MOT_DE_PASSE,
                null, "Info", null));
    }

    private Entreprise creerEntreprise() {
        return entrepriseService.ajouterEntreprise(new Entreprise("Entreprise Stage", null, null, null, null));
    }
}
