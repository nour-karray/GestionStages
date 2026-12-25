package tn.iit.gestionstages.service.impl;

import java.net.URI;
import java.net.URISyntaxException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.model.Etape;
import tn.iit.gestionstages.model.Livrable;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.service.LivrableService;

@Service
@Transactional
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;
    private final EtapeRepository etapeRepository;
    private final ControleAcces controleAcces;

    public LivrableServiceImpl(
            LivrableRepository livrableRepository,
            EtapeRepository etapeRepository,
            ControleAcces controleAcces) {
        this.livrableRepository = livrableRepository;
        this.etapeRepository = etapeRepository;
        this.controleAcces = controleAcces;
    }

    @Override
    public Livrable deposerLivrable(Livrable livrable, Long stageId, Long etudiantId, Long etapeId) {
        Controles.exiger(livrable, "Le livrable");
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(etudiantId, "l'étudiant");
        if (etapeId != null) {
            Controles.exigerId(etapeId, "l'étape");
        }
        livrable.setTitre(Controles.exigerTexte(livrable.getTitre(), "Le titre", 200));
        livrable.setDescription(Controles.texteFacultatif(livrable.getDescription(), "La description",
                Controles.TEXTE_LONG));
        livrable.setLien(verifierLien(livrable.getLien()));
        // Le livrable contient une description, un lien externe, ou les deux
        if (livrable.getDescription() == null && livrable.getLien() == null) {
            throw new RegleMetierException("Une description ou un lien est obligatoire");
        }
        Stage stage = controleAcces.trouverStage(stageId);
        controleAcces.verifierEtudiantDuStage(stage, etudiantId);
        Controles.exigerStageEnCours(stage);
        Etape etape = null;
        if (etapeId != null) {
            etape = etapeRepository.findByIdAndStage_Id(etapeId, stageId)
                    .orElseThrow(() -> new RessourceIntrouvableException("Etape introuvable pour ce stage"));
        }
        livrable.setId(null);
        livrable.setStage(stage);
        livrable.setEtape(etape);
        return livrableRepository.save(livrable);
    }

    @Override
    @Transactional(readOnly = true)
    public Livrable consulterLivrable(Long livrableId, Long utilisateurId) {
        Controles.exigerId(livrableId, "le livrable");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Livrable livrable = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new RessourceIntrouvableException("Livrable introuvable : " + livrableId));
        controleAcces.verifierConsultation(livrable.getStage(), utilisateurId);
        return livrable;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Livrable> listerLivrablesParStage(Long stageId, Long utilisateurId, int page, int taille) {
        Controles.exigerId(stageId, "le stage");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = Controles.pagination(page, taille);
        controleAcces.verifierConsultation(controleAcces.trouverStage(stageId), utilisateurId);
        return livrableRepository.findByStage_IdOrderByDateDepotDescIdDesc(stageId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Livrable> listerLivrablesParEtape(Long etapeId, Long utilisateurId, int page, int taille) {
        Controles.exigerId(etapeId, "l'étape");
        Controles.exigerId(utilisateurId, "l'utilisateur");
        Pageable pageable = Controles.pagination(page, taille);
        Etape etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Etape introuvable : " + etapeId));
        controleAcces.verifierConsultation(etape.getStage(), utilisateurId);
        return livrableRepository.findByEtape_IdOrderByDateDepotDescIdDesc(etapeId, pageable);
    }

    /*
     * Lien externe facultatif : seules les URL absolues HTTP ou HTTPS avec un hôte valide sont acceptées.
     * Les URI mal formées et les schémas javascript, data, file (ou tout autre) sont refusés.
     * Retourne le lien nettoyé, ou null s'il est vide.
     */
    private String verifierLien(String lien) {
        if (lien == null || lien.isBlank()) {
            return null;
        }
        String valeur = lien.trim();
        if (valeur.length() > 2048) {
            throw new RegleMetierException("Le lien ne doit pas dépasser 2048 caractères");
        }
        URI uri;
        try {
            uri = new URI(valeur);
        } catch (URISyntaxException e) {
            throw new RegleMetierException("Le lien est mal formé");
        }
        String schema = uri.getScheme();
        boolean schemaAutorise = schema != null
                && (schema.equalsIgnoreCase("http") || schema.equalsIgnoreCase("https"));
        if (!uri.isAbsolute() || !schemaAutorise) {
            throw new RegleMetierException("Le lien doit être une adresse absolue en http ou https");
        }
        String hote = uri.getHost();
        if (hote == null || hote.isBlank()) {
            throw new RegleMetierException("Le lien doit contenir un nom d'hôte valide");
        }
        return valeur;
    }
}
