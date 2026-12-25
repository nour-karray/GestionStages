package tn.iit.gestionstages.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Entreprise;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EntrepriseService;

@Service
@Transactional
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final Validator validator;

    public EntrepriseServiceImpl(
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository,
            Validator validator) {
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.validator = validator;
    }

    @Override
    public Entreprise ajouterEntreprise(Entreprise entreprise) {
        Controles.exiger(entreprise, "L'entreprise");
        nettoyerChamps(entreprise);
        Controles.valider(validator, entreprise, null);
        entreprise.setId(null);
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public Entreprise modifierEntreprise(Long id, Entreprise entreprise) {
        Controles.exigerId(id, "l'entreprise");
        Controles.exiger(entreprise, "L'entreprise");
        Entreprise existante = consulterEntreprise(id);
        nettoyerChamps(entreprise);
        Controles.valider(validator, entreprise, null);
        existante.setRaisonSociale(entreprise.getRaisonSociale());
        existante.setAdresse(entreprise.getAdresse());
        existante.setEmail(entreprise.getEmail());
        existante.setTelephone(entreprise.getTelephone());
        existante.setSecteurActivite(entreprise.getSecteurActivite());
        return entrepriseRepository.save(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise consulterEntreprise(Long id) {
        Controles.exigerId(id, "l'entreprise");
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Entreprise> listerEntreprises(int page, int taille) {
        return entrepriseRepository.findAll(paginer(page, taille));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Entreprise> rechercherEntreprises(String mc, int page, int taille) {
        Pageable pageable = paginer(page, taille);
        String motCle = mc == null ? "" : mc.trim();
        return entrepriseRepository.findByRaisonSocialeContainingIgnoreCase(motCle, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Entreprise> listerEntreprisesParSecteurActivite(String secteurActivite, int page, int taille) {
        String valeur = Controles.exigerTexte(secteurActivite, "Le secteur d'activité", 100);
        return entrepriseRepository.findBySecteurActiviteIgnoreCase(valeur, paginer(page, taille));
    }

    @Override
    public void supprimerEntreprise(Long id) {
        Entreprise entreprise = consulterEntreprise(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new RegleMetierException("Suppression impossible : l'entreprise est liée à des stages");
        }
        entrepriseRepository.delete(entreprise);
    }

    // Supprime les espaces superflus ; les champs facultatifs vides sont enregistrés à null
    private void nettoyerChamps(Entreprise entreprise) {
        entreprise.setRaisonSociale(Controles.nettoyer(entreprise.getRaisonSociale()));
        entreprise.setAdresse(Controles.nettoyerFacultatif(entreprise.getAdresse()));
        entreprise.setEmail(Controles.nettoyerFacultatif(entreprise.getEmail()));
        entreprise.setTelephone(Controles.nettoyerFacultatif(entreprise.getTelephone()));
        entreprise.setSecteurActivite(Controles.nettoyerFacultatif(entreprise.getSecteurActivite()));
    }

    private Pageable paginer(int page, int taille) {
        return Controles.pagination(page, taille, Sort.by("raisonSociale", "id"));
    }
}
