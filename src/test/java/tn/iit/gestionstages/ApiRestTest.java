package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.model.TypeStage;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Tests de l'API REST de bout en bout (contrôleur, service, repository, base H2),
 * avec de vraies sessions pour les trois rôles.
 */
@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class ApiRestTest {

    private static final String MOT_DE_PASSE = "secret123";
    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Suffixe propre à chaque test : les emails et matricules ne se croisent pas
    private int n;
    private MockHttpSession admin;

    @BeforeEach
    void preparer() throws Exception {
        n = COMPTEUR.incrementAndGet();
        utilisateurRepository.save(new Administrateur("Admin", "Test", "admin" + n + "@iit.tn",
                passwordEncoder.encode(MOT_DE_PASSE), null));
        admin = connecter("admin" + n + "@iit.tn");
    }

    // ===== Authentification et droits =====

    @Test
    void refuseUnAppelSansConnexion() throws Exception {
        mvc.perform(get("/api/stages"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statut").value(401))
                .andExpect(jsonPath("$.chemin").value("/api/stages"));
    }

    @Test
    void refuseDeMauvaisIdentifiantsSansPreciserLaCause() throws Exception {
        String attendu = "Email ou mot de passe incorrect";
        mvc.perform(json(post("/api/auth/connexion"), identifiants("admin" + n + "@iit.tn", "mauvais")))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value(attendu));
        mvc.perform(json(post("/api/auth/connexion"), identifiants("inconnu@iit.tn", MOT_DE_PASSE)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value(attendu));
    }

    @Test
    void renvoieLUtilisateurConnectePuisFermeLaSession() throws Exception {
        mvc.perform(get("/api/auth/moi").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMINISTRATEUR"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
        mvc.perform(post("/api/auth/deconnexion").session(admin)).andExpect(status().isNoContent());
        assertThat(admin.isInvalid()).isTrue();
    }

    @Test
    void reserveLaGestionALAdministrateur() throws Exception {
        creerEtudiant("a");
        MockHttpSession etudiant = connecter(emailEtudiant("a"));

        mvc.perform(get("/api/etudiants").session(etudiant)).andExpect(status().isForbidden());
        mvc.perform(get("/api/statistiques").session(etudiant)).andExpect(status().isForbidden());
        mvc.perform(get("/api/stages").session(etudiant)).andExpect(status().isForbidden());
        mvc.perform(get("/api/moi/reunions").session(etudiant)).andExpect(status().isForbidden());
    }

    @Test
    void coupeLAccesDUnCompteDesactivePendantSaSession() throws Exception {
        int id = creerEtudiant("a");
        MockHttpSession etudiant = connecter(emailEtudiant("a"));
        mvc.perform(patch("/api/etudiants/" + id + "/desactivation").session(admin)).andExpect(status().isNoContent());

        mvc.perform(get("/api/moi/stages").session(etudiant)).andExpect(status().isUnauthorized());
    }

    // ===== CRUD, validation et erreurs =====

    @Test
    void creeUnEtudiantSansJamaisExposerSonMotDePasse() throws Exception {
        mvc.perform(json(post("/api/etudiants"), etudiantJson("a", MOT_DE_PASSE)).session(admin))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/etudiants/")))
                .andExpect(jsonPath("$.actif").value(true))
                .andExpect(content().string(not(containsString("motDePasse"))))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void signaleChaqueChampInvalide() throws Exception {
        mvc.perform(json(post("/api/entreprises"), "{\"raisonSociale\":\"\",\"email\":\"pas-un-email\"}").session(admin))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.raisonSociale").exists())
                .andExpect(jsonPath("$.champs.email").exists());
    }

    @Test
    void traduitLesErreursEnCodesHttp() throws Exception {
        creerEtudiant("a");
        mvc.perform(json(post("/api/etudiants"), etudiantJson("a", MOT_DE_PASSE)).session(admin))
                .andExpect(status().isConflict());
        mvc.perform(json(post("/api/etudiants"), etudiantJson("b", "court")).session(admin))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/api/entreprises/999999").session(admin)).andExpect(status().isNotFound());
        mvc.perform(get("/api/entreprises/abc").session(admin)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/stages?statut=INCONNU").session(admin)).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/entreprises"), "{mal forme").session(admin)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/entreprises?page=-1").session(admin)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void modifieRechercheEtSupprimeUneEntreprise() throws Exception {
        int id = creerEntreprise();
        mvc.perform(json(put("/api/entreprises/" + id), "{\"raisonSociale\":\"Renommee" + n + "\"}").session(admin))
                .andExpect(status().isOk());
        mvc.perform(get("/api/entreprises").param("mc", "renommee" + n).session(admin))
                .andExpect(jsonPath("$.contenu", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(delete("/api/entreprises/" + id).session(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/entreprises/" + id).session(admin)).andExpect(status().isNotFound());
    }

    @Test
    void limiteLaTailleDesPages() throws Exception {
        mvc.perform(get("/api/entreprises?taille=5000").session(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.taille").value(100));
    }

    // ===== Profil =====

    @Test
    void modifieSonProfilSansToucherAuxChampsAdministratifs() throws Exception {
        int id = creerEtudiant("a");
        MockHttpSession etudiant = connecter(emailEtudiant("a"));
        String nouvelEmail = "nouveau" + n + "@iit.tn";

        // Le matricule envoyé en plus est ignoré : il n'existe pas dans ProfilRequete
        mvc.perform(json(put("/api/profil"), "{\"nom\":\"Nouveau\",\"prenom\":\"Nom\",\"email\":\"" + nouvelEmail
                + "\",\"telephone\":\"20111222\",\"matricule\":\"PIRATE\"}").session(etudiant))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.telephone").value("20111222"))
                .andExpect(jsonPath("$.matricule").value("M-a" + n))
                .andExpect(content().string(not(containsString("$2a$"))));
        mvc.perform(get("/api/auth/moi").session(etudiant)).andExpect(jsonPath("$.nom").value("Nouveau"));
        connecter(nouvelEmail);
    }

    @Test
    void refuseUnProfilInvalideOuUnEmailDejaPris() throws Exception {
        String debut = "{\"nom\":\"Admin\",\"prenom\":\"Test\",\"email\":\"";
        creerEtudiant("a");
        mvc.perform(get("/api/profil")).andExpect(status().isUnauthorized());
        mvc.perform(json(put("/api/profil"), debut + "pas-un-email\"}").session(admin))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.champs.email").exists());
        mvc.perform(json(put("/api/profil"), debut + emailEtudiant("a") + "\"}").session(admin))
                .andExpect(status().isConflict());
        mvc.perform(json(put("/api/profil"), debut + "admin" + n + "@iit.tn\",\"fonction\":\"Directeur\"}").session(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.fonction").value("Directeur"));
    }

    @Test
    void changeSonMotDePasseEnDonnantLActuel() throws Exception {
        creerEtudiant("a");
        MockHttpSession etudiant = connecter(emailEtudiant("a"));
        mvc.perform(json(put("/api/profil/mot-de-passe"), motsDePasse("mauvais", "nouveau123")).session(etudiant))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(json(put("/api/profil/mot-de-passe"), motsDePasse(MOT_DE_PASSE, "court")).session(etudiant))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(json(put("/api/profil/mot-de-passe"), motsDePasse(MOT_DE_PASSE, "nouveau123")).session(etudiant))
                .andExpect(status().isNoContent());
        mvc.perform(json(post("/api/auth/connexion"), identifiants(emailEtudiant("a"), MOT_DE_PASSE)))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/connexion"), identifiants(emailEtudiant("a"), "nouveau123")))
                .andExpect(status().isOk());
    }

    // ===== Scénario complet d'un stage =====

    @Test
    void suitUnStageDeLaCreationALaCloture() throws Exception {
        int etudiantId = creerEtudiant("a");
        int enseignantId = creerEnseignant("p");
        int stage = creerStage(etudiantId, creerEntreprise());
        MockHttpSession etudiant = connecter(emailEtudiant("a"));
        MockHttpSession enseignant = connecter(emailEnseignant("p"));

        // Démarrage refusé sans encadrant, accepté après l'affectation
        action("/api/stages/" + stage + "/demarrage", admin).andExpect(status().isUnprocessableEntity());
        mvc.perform(json(post("/api/stages/" + stage + "/encadrant"), "{\"enseignantId\":" + enseignantId + "}").session(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.enseignant.id").value(enseignantId));
        action("/api/stages/" + stage + "/demarrage", admin).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_COURS"));
        mvc.perform(get("/api/moi/etudiants").session(enseignant)).andExpect(jsonPath("$.contenu[0].id").value(etudiantId));

        // L'encadrant ajoute une étape, l'étudiant la soumet, une correction est demandée puis l'étape est validée
        int etape = id(mvc.perform(json(post("/api/stages/" + stage + "/etapes"), "{\"titre\":\"Conception\"}")
                .session(enseignant)).andExpect(status().isCreated()));
        action("/api/etapes/" + etape + "/debut", etudiant).andExpect(jsonPath("$.statut").value("EN_COURS"));
        action("/api/etapes/" + etape + "/validation", enseignant).andExpect(status().isUnprocessableEntity());
        action("/api/etapes/" + etape + "/soumission", etudiant).andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
        action("/api/etapes/" + etape + "/validation", etudiant).andExpect(status().isForbidden());
        mvc.perform(json(post("/api/etapes/" + etape + "/correction"), "{\"commentaire\":\"A completer\"}")
                .session(enseignant)).andExpect(jsonPath("$.statut").value("A_CORRIGER"));
        mvc.perform(get("/api/stages/" + stage + "/observations").session(etudiant))
                .andExpect(jsonPath("$.contenu[0].commentaire").value("A completer"))
                .andExpect(jsonPath("$.contenu[0].etape.id").value(etape));
        action("/api/etapes/" + etape + "/debut", etudiant).andExpect(status().isOk());
        action("/api/etapes/" + etape + "/soumission", etudiant).andExpect(status().isOk());
        action("/api/etapes/" + etape + "/validation", enseignant).andExpect(jsonPath("$.validePar.id").value(enseignantId));

        // Avancement, livrable et progression
        mvc.perform(json(post("/api/stages/" + stage + "/avancements"), "{\"description\":\"Fait\",\"pourcentage\":40}")
                .session(etudiant)).andExpect(status().isCreated());
        mvc.perform(json(post("/api/stages/" + stage + "/avancements"), "{\"description\":\"Trop\",\"pourcentage\":140}")
                .session(etudiant)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.champs.pourcentage").exists());
        mvc.perform(json(post("/api/stages/" + stage + "/livrables"),
                "{\"titre\":\"Rapport\",\"lien\":\"javascript:alert(1)\"}").session(etudiant))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(json(post("/api/stages/" + stage + "/livrables"),
                "{\"titre\":\"Rapport\",\"lien\":\"https://example.com/r.pdf\",\"etapeId\":" + etape + "}").session(etudiant))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/etapes/" + etape + "/livrables").session(enseignant))
                .andExpect(jsonPath("$.contenu", hasSize(1)));
        mvc.perform(get("/api/stages/" + stage + "/progression").session(etudiant))
                .andExpect(jsonPath("$.avancementDeclare").value(40))
                .andExpect(jsonPath("$.etapesValidees").value(100.0));

        // Réunion planifiée, annulée automatiquement à la clôture du stage
        String dans7Jours = LocalDate.now().plusDays(7) + "T10:00";
        int reunion = id(mvc.perform(json(post("/api/stages/" + stage + "/reunions"),
                "{\"objet\":\"Point\",\"dateHeure\":\"" + dans7Jours + "\"}").session(enseignant))
                .andExpect(status().isCreated()));
        mvc.perform(get("/api/moi/reunions").session(enseignant)).andExpect(jsonPath("$.contenu[0].id").value(reunion));
        action("/api/stages/" + stage + "/fin", admin).andExpect(status().isOk());
        mvc.perform(get("/api/reunions/" + reunion).session(etudiant)).andExpect(jsonPath("$.statut").value("ANNULEE"));
    }

    @Test
    void remplaceLEncadrantPuisAnnuleLeStage() throws Exception {
        int stage = creerStage(creerEtudiant("a"), creerEntreprise());
        String premier = "{\"enseignantId\":" + creerEnseignant("p") + "}";
        int secondId = creerEnseignant("q");
        String second = "{\"enseignantId\":" + secondId + "}";

        // Remplacer n'est possible qu'après une première affectation, et affecter ne remplace pas
        mvc.perform(json(put("/api/stages/" + stage + "/encadrant"), second).session(admin))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(json(post("/api/stages/" + stage + "/encadrant"), premier).session(admin)).andExpect(status().isOk());
        mvc.perform(json(post("/api/stages/" + stage + "/encadrant"), second).session(admin))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(json(put("/api/stages/" + stage + "/encadrant"), second).session(admin))
                .andExpect(jsonPath("$.enseignant.id").value(secondId));
        action("/api/stages/" + stage + "/annulation", admin).andExpect(jsonPath("$.statut").value("ANNULE"));
        action("/api/stages/" + stage + "/demarrage", admin).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void enregistreLeCompteRenduDUneReunion() throws Exception {
        int stage = creerStage(creerEtudiant("a"), creerEntreprise());
        int enseignantId = creerEnseignant("p");
        mvc.perform(json(post("/api/stages/" + stage + "/encadrant"), "{\"enseignantId\":" + enseignantId + "}")
                .session(admin)).andExpect(status().isOk());
        MockHttpSession enseignant = connecter(emailEnseignant("p"));
        int reunion = id(mvc.perform(json(post("/api/stages/" + stage + "/reunions"),
                "{\"objet\":\"Point\",\"dateHeure\":\"" + LocalDate.now().plusDays(3) + "T09:30\"}").session(enseignant)));

        mvc.perform(json(post("/api/reunions/" + reunion + "/compte-rendu"), "{\"compteRendu\":\"Tout avance\"}")
                .session(enseignant)).andExpect(jsonPath("$.statut").value("REALISEE"));
        action("/api/reunions/" + reunion + "/annulation", enseignant).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void cacheUnStageAuxUtilisateursNonConcernes() throws Exception {
        int stage = creerStage(creerEtudiant("a"), creerEntreprise());
        creerEtudiant("b");
        creerEnseignant("p");
        for (MockHttpSession autre : new MockHttpSession[] {
                connecter(emailEtudiant("b")), connecter(emailEnseignant("p"))}) {
            mvc.perform(get("/api/stages/" + stage).session(autre)).andExpect(status().isForbidden());
            mvc.perform(get("/api/stages/" + stage + "/livrables").session(autre)).andExpect(status().isForbidden());
            mvc.perform(get("/api/moi/stages").session(autre)).andExpect(jsonPath("$.totalElements").value(0));
        }
    }

    @Test
    void listeLesStagesDUneEntrepriseEtDUnEnseignant() throws Exception {
        int entreprise = creerEntreprise();
        int enseignant = creerEnseignant("p");
        int stage = creerStage(creerEtudiant("a"), entreprise);
        mvc.perform(get("/api/stages?enseignantId=" + enseignant).session(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(json(post("/api/stages/" + stage + "/encadrant"), "{\"enseignantId\":" + enseignant + "}").session(admin))
                .andExpect(status().isOk());
        for (String filtre : new String[] {"entrepriseId=" + entreprise, "enseignantId=" + enseignant}) {
            mvc.perform(get("/api/stages?" + filtre).session(admin))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.contenu[0].id").value(stage));
        }
        mvc.perform(get("/api/stages?entrepriseId=999999").session(admin)).andExpect(status().isNotFound());
    }

    @Test
    void fournitLesStatistiquesParStatutEtParType() throws Exception {
        creerStage(creerEtudiant("a"), creerEntreprise());
        mvc.perform(get("/api/statistiques").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stages").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.stagesSansEncadrant").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.stagesParStatut.EN_ATTENTE").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.stagesParType.PFE").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void fournitLesListesDeValeursAvecLeursLibelles() throws Exception {
        mvc.perform(get("/api/referentiels")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/referentiels").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutsStage", hasSize(StatutStage.values().length)))
                .andExpect(jsonPath("$.typesStage", hasSize(TypeStage.values().length)))
                .andExpect(jsonPath("$.statutsEtape[0].valeur").value("A_FAIRE"))
                .andExpect(jsonPath("$.statutsEtape[0].texte").value("À faire"));
    }

    // ===== Interface CSR (ses fichiers sont générés par Vite, absents tant que npm run build n'a pas été lancé) =====

    @Test
    void redirigeVersLInterfaceCsrSansConnexion() throws Exception {
        mvc.perform(get("/app")).andExpect(redirectedUrl("/app/index.html"));
    }

    // ===== Outils =====

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requete, String corps) {
        return requete.contentType(MediaType.APPLICATION_JSON).content(corps);
    }

    private ResultActions action(String adresse, MockHttpSession session) throws Exception {
        return mvc.perform(post(adresse).session(session));
    }

    private MockHttpSession connecter(String email) throws Exception {
        return (MockHttpSession) mvc.perform(json(post("/api/auth/connexion"), identifiants(email, MOT_DE_PASSE)))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    private String identifiants(String email, String motDePasse) {
        return "{\"email\":\"" + email + "\",\"motDePasse\":\"" + motDePasse + "\"}";
    }

    private String motsDePasse(String actuel, String nouveau) {
        return "{\"motDePasseActuel\":\"" + actuel + "\",\"nouveauMotDePasse\":\"" + nouveau + "\"}";
    }

    private int id(ResultActions resultat) throws Exception {
        return JsonPath.read(resultat.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private String emailEtudiant(String nom) {
        return "etudiant-" + nom + n + "@iit.tn";
    }

    private String emailEnseignant(String nom) {
        return "enseignant-" + nom + n + "@iit.tn";
    }

    private String etudiantJson(String nom, String motDePasse) {
        return "{\"nom\":\"Test\",\"prenom\":\"" + nom + "\",\"email\":\"" + emailEtudiant(nom) + "\",\"motDePasse\":\""
                + motDePasse + "\",\"matricule\":\"M-" + nom + n + "\",\"specialite\":\"GL\",\"niveau\":\"3A\"}";
    }

    private int creerEtudiant(String nom) throws Exception {
        return id(mvc.perform(json(post("/api/etudiants"), etudiantJson(nom, MOT_DE_PASSE)).session(admin))
                .andExpect(status().isCreated()));
    }

    private int creerEnseignant(String nom) throws Exception {
        return id(mvc.perform(json(post("/api/enseignants"), "{\"nom\":\"Prof\",\"prenom\":\"" + nom + "\",\"email\":\""
                + emailEnseignant(nom) + "\",\"motDePasse\":\"" + MOT_DE_PASSE + "\",\"departement\":\"Info\"}")
                .session(admin)).andExpect(status().isCreated()));
    }

    private int creerEntreprise() throws Exception {
        return id(mvc.perform(json(post("/api/entreprises"), "{\"raisonSociale\":\"Entreprise" + n + "\"}").session(admin))
                .andExpect(status().isCreated()));
    }

    private int creerStage(int etudiantId, int entrepriseId) throws Exception {
        return id(mvc.perform(json(post("/api/stages"), "{\"sujet\":\"Sujet" + n + "\",\"dateDebut\":\""
                + LocalDate.now() + "\",\"dateFin\":\"" + LocalDate.now().plusMonths(4) + "\",\"typeStage\":\"PFE\","
                + "\"etudiantId\":" + etudiantId + ",\"entrepriseId\":" + entrepriseId + "}").session(admin))
                .andExpect(status().isCreated()));
    }
}
