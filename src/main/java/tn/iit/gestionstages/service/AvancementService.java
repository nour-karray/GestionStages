package tn.iit.gestionstages.service;

import java.util.Optional;

import org.springframework.data.domain.Page;

import tn.iit.gestionstages.model.Avancement;

/**
 * Contrat métier pour la déclaration et la consultation de
 * l'avancement d'un étudiant sur son stage.
 */
public interface AvancementService {

    // Crée une nouvelle déclaration d'avancement (historique conservé, date générée par l'entité)
    Avancement declarerAvancement(Long stageId, Long etudiantId, String description, int pourcentage);

    // Historique des déclarations, de la plus récente à la plus ancienne
    Page<Avancement> consulterHistoriqueAvancement(Long stageId, Long utilisateurId, int page, int taille);

    // Dernière déclaration ; vide si le stage n'a encore aucune déclaration
    Optional<Avancement> consulterDernierAvancement(Long stageId, Long utilisateurId);

    // Pourcentage de la dernière déclaration ; 0 si aucune déclaration n'existe
    int consulterAvancementActuel(Long stageId, Long utilisateurId);
}
