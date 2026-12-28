package tn.iit.gestionstages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Tests de la sécurité des pages web (/web/**), avec de vrais comptes en base H2.
 */
@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class SecuriteWebTest {

    private static final String MOT_DE_PASSE = "secret123";
    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String admin;
    private String enseignant;
    private String etudiant;

    @BeforeEach
    void preparer() {
        int n = COMPTEUR.incrementAndGet();
        String hash = passwordEncoder.encode(MOT_DE_PASSE);
        admin = "web-admin" + n + "@iit.tn";
        enseignant = "web-enseignant" + n + "@iit.tn";
        etudiant = "web-etudiant" + n + "@iit.tn";
        utilisateurRepository.save(new Administrateur("Admin", "Web", admin, hash, null));
        utilisateurRepository.save(new Enseignant("Prof", "Web", enseignant, hash, null, "Info", null));
        utilisateurRepository.save(new Etudiant("Etudiant", "Web", etudiant, hash, "WEB-" + n, "GL", "3A", null));
    }

    @Test
    void demandeLaConnexionAvantToutePage() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/web"));
        for (String page : new String[] {"/web/accueil", "/web/admin", "/web/enseignant", "/web/etudiant"}) {
            mvc.perform(get(page)).andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/web/connexion"));
        }
    }

    // La page du projet est publique et mène aux deux interfaces, avec ou sans connexion
    @Test
    void ouvreLaPageDuProjetSansConnexion() throws Exception {
        mvc.perform(get("/web")).andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/web/accueil\"")))
                .andExpect(content().string(containsString("Interface CSR")))
                .andExpect(content().string(not(containsString("Se déconnecter"))));
        mvc.perform(get("/web").session(connecter(etudiant))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Se déconnecter")));
        mvc.perform(get("/web/connexion")).andExpect(content().string(containsString("Accueil du projet")));
    }

    // Sans ces fichiers, l'accueil et la connexion s'afficheraient sans style ni photo
    @Test
    void sertLeStyleEtLesImagesSansConnexion() throws Exception {
        for (String fichier : new String[] {"/css/style-web.css", "/images/icones.svg", "/images/accueil-etudiants.jpg"}) {
            mvc.perform(get(fichier)).andExpect(status().isOk());
        }
    }

    @Test
    void afficheLeFormulaireAvecSonJetonCsrf() throws Exception {
        mvc.perform(get("/web/connexion")).andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(get("/css/bootstrap.min.css")).andExpect(status().isOk());
    }

    @Test
    void dirigeChaqueRoleVersSonEspace() throws Exception {
        verifierEspace(admin, "/web/admin", "Tableau de bord");
        verifierEspace(enseignant, "/web/enseignant", "Espace Enseignant");
        verifierEspace(etudiant, "/web/etudiant", "Espace Étudiant");
    }

    @Test
    void refuseLEspaceDUnAutreRole() throws Exception {
        verifierRefus(etudiant, "/web/admin", "/web/enseignant");
        verifierRefus(enseignant, "/web/admin/etudiants", "/web/etudiant");
        verifierRefus(admin, "/web/enseignant", "/web/etudiant");
        mvc.perform(get("/web/acces-refuse").session(connecter(etudiant)))
                .andExpect(content().string(containsString("Accès refusé")));
    }

    @Test
    void refuseLesMauvaisIdentifiantsEtLesComptesDesactives() throws Exception {
        envoyer(admin, "mauvais").andExpect(redirectedUrl("/web/connexion?erreur"));
        envoyer("inconnu@iit.tn", MOT_DE_PASSE).andExpect(redirectedUrl("/web/connexion?erreur"));
        desactiver(etudiant);
        envoyer(etudiant, MOT_DE_PASSE).andExpect(redirectedUrl("/web/connexion?erreur"));
    }

    @Test
    void fermeLaSessionDUnCompteDesactive() throws Exception {
        MockHttpSession session = connecter(etudiant);
        desactiver(etudiant);
        mvc.perform(get("/web/etudiant").session(session)).andExpect(redirectedUrl("/web/connexion?desactive"));
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void deconnecteEtRefuseUnFormulaireSansJeton() throws Exception {
        MockHttpSession session = connecter(admin);
        mvc.perform(post("/web/deconnexion").session(session)).andExpect(redirectedUrl("/web/connexion?expiree"));
        assertThat(session.isInvalid()).isFalse();
        mvc.perform(post("/web/deconnexion").session(session).with(csrf()))
                .andExpect(redirectedUrl("/web/connexion?deconnecte"));
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void afficheLeMenuDuRoleDansLeModeleCommun() throws Exception {
        verifierMenu(admin, "/web/admin", "Entreprises", "Mes étudiants", "Mes stages");
        verifierMenu(enseignant, "/web/enseignant", "Mes étudiants", "Entreprises", "Mes stages");
        verifierMenu(etudiant, "/web/etudiant", "Mes stages", "Entreprises", "Mes étudiants");
        // Avant la connexion : le modèle commun, mais sans menu ni bouton de déconnexion
        mvc.perform(get("/web/connexion"))
                .andExpect(content().string(containsString("<title>Connexion - Gestion des stages</title>")))
                .andExpect(content().string(containsString("<footer")))
                .andExpect(content().string(not(containsString("Menu principal"))))
                .andExpect(content().string(not(containsString("Se déconnecter"))));
    }

    // L'API garde sa propre connexion : une session web ne donne aucun droit sur /api
    @Test
    void neChangePasLeControleDeLApi() throws Exception {
        mvc.perform(get("/api/stages").session(connecter(admin))).andExpect(status().isUnauthorized());
    }

    // ===== Outils =====

    private void verifierEspace(String email, String adresse, String titre) throws Exception {
        MockHttpSession session = connecter(email);
        mvc.perform(get("/web/accueil").session(session)).andExpect(redirectedUrl(adresse));
        mvc.perform(get(adresse).session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString(titre)));
        mvc.perform(get("/web/connexion").session(session)).andExpect(redirectedUrl("/web/accueil"));
    }

    private void verifierMenu(String email, String adresse, String lien, String... liensDesAutres) throws Exception {
        ResultActions page = mvc.perform(get(adresse).session(connecter(email)))
                .andExpect(content().string(containsString("Se déconnecter")))
                .andExpect(content().string(containsString("<footer")))
                .andExpect(content().string(containsString(">" + lien + "</a>")));
        for (String autre : liensDesAutres) {
            page.andExpect(content().string(not(containsString(">" + autre + "</a>"))));
        }
    }

    private void verifierRefus(String email, String... adresses) throws Exception {
        MockHttpSession session = connecter(email);
        for (String adresse : adresses) {
            mvc.perform(get(adresse).session(session)).andExpect(status().isForbidden())
                    .andExpect(forwardedUrl("/web/acces-refuse"));
        }
    }

    private MockHttpSession connecter(String email) throws Exception {
        return (MockHttpSession) envoyer(email, MOT_DE_PASSE).andExpect(redirectedUrl("/web/accueil"))
                .andReturn().getRequest().getSession(false);
    }

    private ResultActions envoyer(String email, String motDePasse) throws Exception {
        return mvc.perform(post("/web/connexion").param("username", email).param("password", motDePasse).with(csrf()));
    }

    private void desactiver(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email).orElseThrow();
        utilisateur.setActif(false);
        utilisateurRepository.save(utilisateur);
    }
}
