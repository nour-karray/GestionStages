package tn.iit.gestionstages.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.EnseignantService;

@Service
@Transactional
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final StageRepository stageRepository;
    private final ObservationRepository observationRepository;
    private final EtapeRepository etapeRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    public EnseignantServiceImpl(
            EnseignantRepository enseignantRepository,
            UtilisateurRepository utilisateurRepository,
            StageRepository stageRepository,
            ObservationRepository observationRepository,
            EtapeRepository etapeRepository,
            PasswordEncoder passwordEncoder,
            Validator validator) {
        this.enseignantRepository = enseignantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stageRepository = stageRepository;
        this.observationRepository = observationRepository;
        this.etapeRepository = etapeRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @Override
    public Enseignant ajouterEnseignant(Enseignant enseignant) {
        Controles.exiger(enseignant, "L'enseignant");
        nettoyerChamps(enseignant);
        // Création : le mot de passe en clair est obligatoire, puis haché
        Controles.verifierMotDePasse(enseignant.getMotDePasse());
        Controles.valider(validator, enseignant, "motDePasse");
        if (utilisateurRepository.existsByEmailIgnoreCase(enseignant.getEmail())) {
            throw new DonneeDupliqueeException("Email déjà utilisé : " + enseignant.getEmail());
        }
        enseignant.setId(null);
        enseignant.setActif(true);
        enseignant.setMotDePasse(passwordEncoder.encode(enseignant.getMotDePasse()));
        return enseignantRepository.save(enseignant);
    }

    @Override
    public Enseignant modifierEnseignant(Long id, Enseignant enseignant) {
        Controles.exigerId(id, "l'enseignant");
        Controles.exiger(enseignant, "L'enseignant");
        Enseignant existant = consulterEnseignant(id);
        nettoyerChamps(enseignant);
        // Modification : le mot de passe de l'objet reçu est ignoré
        Controles.valider(validator, enseignant, "motDePasse");
        if (utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(enseignant.getEmail(), id)) {
            throw new DonneeDupliqueeException("Email déjà utilisé : " + enseignant.getEmail());
        }
        // L'identifiant, l'état actif, les stages et le hachage du mot de passe sont conservés
        existant.setNom(enseignant.getNom());
        existant.setPrenom(enseignant.getPrenom());
        existant.setEmail(enseignant.getEmail());
        existant.setGrade(enseignant.getGrade());
        existant.setDepartement(enseignant.getDepartement());
        existant.setTelephone(enseignant.getTelephone());
        return enseignantRepository.save(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant consulterEnseignant(Long id) {
        Controles.exigerId(id, "l'enseignant");
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> listerEnseignants(int page, int taille) {
        return enseignantRepository.findAll(paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> rechercherEnseignants(String mc, int page, int taille) {
        Pageable pageable = paginer(page, taille);
        String motCle = mc == null ? "" : mc.trim();
        return enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
                motCle, motCle, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> listerEnseignantsParDepartement(String departement, int page, int taille) {
        String valeur = Controles.exigerTexte(departement, "Le département", 100);
        return enseignantRepository.findByDepartementIgnoreCase(valeur, paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> listerEnseignantsActifs(int page, int taille) {
        return enseignantRepository.findByActifTrue(paginer(page, taille));
    }

    @Override
    public void desactiverEnseignant(Long id) {
        Enseignant enseignant = consulterEnseignant(id);
        if (stageRepository.existsByEnseignantIdAndStatut(id, StatutStage.EN_ATTENTE)
                || stageRepository.existsByEnseignantIdAndStatut(id, StatutStage.EN_COURS)) {
            throw new RegleMetierException("Réaffectez d'abord les stages ouverts de cet enseignant");
        }
        enseignant.setActif(false);
        enseignantRepository.save(enseignant);
    }

    @Override
    public void supprimerEnseignant(Long id) {
        Enseignant enseignant = consulterEnseignant(id);
        if (stageRepository.existsByEnseignantId(id)
                || observationRepository.existsByEnseignant_Id(id)
                || etapeRepository.existsByValidePar_Id(id)) {
            throw new RegleMetierException("Suppression impossible : l'enseignant possède un historique");
        }
        enseignantRepository.delete(enseignant);
    }

    // Supprime les espaces superflus ; l'email est normalisé en minuscules (Locale.ROOT)
    private void nettoyerChamps(Enseignant enseignant) {
        enseignant.setNom(Controles.nettoyer(enseignant.getNom()));
        enseignant.setPrenom(Controles.nettoyer(enseignant.getPrenom()));
        enseignant.setEmail(Controles.normaliserEmail(enseignant.getEmail()));
        enseignant.setGrade(Controles.nettoyerFacultatif(enseignant.getGrade()));
        enseignant.setDepartement(Controles.nettoyer(enseignant.getDepartement()));
        enseignant.setTelephone(Controles.nettoyerFacultatif(enseignant.getTelephone()));
    }

    private Pageable paginer(int page, int taille) {
        return Controles.pagination(page, taille, Sort.by("nom", "prenom", "id"));
    }
}
