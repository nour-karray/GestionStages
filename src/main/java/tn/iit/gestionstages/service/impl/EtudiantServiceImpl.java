package tn.iit.gestionstages.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.EtudiantService;

@Service
@Transactional
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final StageRepository stageRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    public EtudiantServiceImpl(
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            UtilisateurRepository utilisateurRepository,
            StageRepository stageRepository,
            PasswordEncoder passwordEncoder,
            Validator validator) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stageRepository = stageRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @Override
    public Etudiant ajouterEtudiant(Etudiant etudiant) {
        Controles.exiger(etudiant, "L'étudiant");
        nettoyerChamps(etudiant);
        // Création : le mot de passe en clair est obligatoire, puis haché
        Controles.verifierMotDePasse(etudiant.getMotDePasse());
        Controles.valider(validator, etudiant, "motDePasse");
        if (utilisateurRepository.existsByEmailIgnoreCase(etudiant.getEmail())) {
            throw new DonneeDupliqueeException("Email déjà utilisé : " + etudiant.getEmail());
        }
        if (etudiantRepository.existsByMatriculeIgnoreCase(etudiant.getMatricule())) {
            throw new DonneeDupliqueeException("Matricule déjà utilisé : " + etudiant.getMatricule());
        }
        etudiant.setId(null);
        etudiant.setActif(true);
        etudiant.setMotDePasse(passwordEncoder.encode(etudiant.getMotDePasse()));
        return etudiantRepository.save(etudiant);
    }

    @Override
    public Etudiant modifierEtudiant(Long id, Etudiant etudiant) {
        Controles.exigerId(id, "l'étudiant");
        Controles.exiger(etudiant, "L'étudiant");
        Etudiant existant = consulterEtudiant(id);
        nettoyerChamps(etudiant);
        // Modification : le mot de passe de l'objet reçu est ignoré
        Controles.valider(validator, etudiant, "motDePasse");
        if (utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(etudiant.getEmail(), id)) {
            throw new DonneeDupliqueeException("Email déjà utilisé : " + etudiant.getEmail());
        }
        if (etudiantRepository.existsByMatriculeIgnoreCaseAndIdNot(etudiant.getMatricule(), id)) {
            throw new DonneeDupliqueeException("Matricule déjà utilisé : " + etudiant.getMatricule());
        }
        // L'identifiant, l'état actif, les stages et le hachage du mot de passe sont conservés
        existant.setNom(etudiant.getNom());
        existant.setPrenom(etudiant.getPrenom());
        existant.setEmail(etudiant.getEmail());
        existant.setMatricule(etudiant.getMatricule());
        existant.setSpecialite(etudiant.getSpecialite());
        existant.setNiveau(etudiant.getNiveau());
        existant.setTelephone(etudiant.getTelephone());
        return etudiantRepository.save(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant consulterEtudiant(Long id) {
        Controles.exigerId(id, "l'étudiant");
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Etudiant introuvable : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> listerEtudiants(int page, int taille) {
        return etudiantRepository.findAll(paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> rechercherEtudiants(String mc, int page, int taille) {
        Pageable pageable = paginer(page, taille);
        String motCle = mc == null ? "" : mc.trim();
        return etudiantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCase(
                        motCle, motCle, motCle, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> listerEtudiantsParSpecialite(String specialite, int page, int taille) {
        String valeur = Controles.exigerTexte(specialite, "La spécialité", 100);
        return etudiantRepository.findBySpecialiteIgnoreCase(valeur, paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> listerEtudiantsParNiveau(String niveau, int page, int taille) {
        String valeur = Controles.exigerTexte(niveau, "Le niveau", 100);
        return etudiantRepository.findByNiveauIgnoreCase(valeur, paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> listerEtudiantsParEnseignant(Long enseignantId, int page, int taille) {
        Controles.exigerId(enseignantId, "l'enseignant");
        Pageable pageable = paginer(page, taille);
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new RessourceIntrouvableException("Enseignant introuvable : " + enseignantId);
        }
        return etudiantRepository.findDistinctByStages_Enseignant_Id(enseignantId, pageable);
    }

    // Le verrou sur l'étudiant sérialise la désactivation avec le démarrage ou la création d'un stage
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void desactiverEtudiant(Long id) {
        Controles.exigerId(id, "l'étudiant");
        Etudiant etudiant = etudiantRepository.findWithLockById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Etudiant introuvable : " + id));
        if (stageRepository.existsByEtudiantIdAndStatut(id, StatutStage.EN_ATTENTE)
                || stageRepository.existsByEtudiantIdAndStatut(id, StatutStage.EN_COURS)) {
            throw new RegleMetierException(
                    "Désactivation impossible : l'étudiant a un stage en attente ou en cours");
        }
        etudiant.setActif(false);
        etudiantRepository.save(etudiant);
    }

    @Override
    public void supprimerEtudiant(Long id) {
        Etudiant etudiant = consulterEtudiant(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new RegleMetierException("Suppression impossible : l'étudiant possède des stages");
        }
        etudiantRepository.delete(etudiant);
    }

    // Supprime les espaces superflus ; l'email est normalisé en minuscules (Locale.ROOT)
    private void nettoyerChamps(Etudiant etudiant) {
        etudiant.setNom(Controles.nettoyer(etudiant.getNom()));
        etudiant.setPrenom(Controles.nettoyer(etudiant.getPrenom()));
        etudiant.setEmail(Controles.normaliserEmail(etudiant.getEmail()));
        etudiant.setMatricule(Controles.nettoyer(etudiant.getMatricule()));
        etudiant.setSpecialite(Controles.nettoyer(etudiant.getSpecialite()));
        etudiant.setNiveau(Controles.nettoyer(etudiant.getNiveau()));
        etudiant.setTelephone(Controles.nettoyerFacultatif(etudiant.getTelephone()));
    }

    private Pageable paginer(int page, int taille) {
        return Controles.pagination(page, taille, Sort.by("nom", "prenom", "id"));
    }
}
