package tn.iit.gestionstages.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.model.Stage;
import tn.iit.gestionstages.model.StatutStage;

/**
 * Contrôles simples partagés par les services : paramètres obligatoires,
 * pagination, validation Jakarta, mot de passe et état d'un stage.
 * Toutes les erreurs sont signalées par RegleMetierException avec un message en français.
 */
final class Controles {

    // Longueur maximale retenue pour les champs TEXT (commentaires, descriptions...)
    static final int TEXTE_LONG = 10000;

    // Longueur minimale d'un mot de passe à la création (choix du projet)
    static final int MOT_DE_PASSE_MIN = 8;

    // BCrypt ne traite que les 72 premiers octets : au-delà, on refuse au lieu de tronquer
    static final int MOT_DE_PASSE_MAX_OCTETS = 72;

    private Controles() {
    }

    // ===== Paramètres obligatoires =====

    static void exigerId(Long id, String libelle) {
        if (id == null || id <= 0) {
            throw new RegleMetierException(
                    "Identifiant invalide pour " + libelle + " : un nombre strictement positif est attendu");
        }
    }

    static <T> T exiger(T valeur, String libelle) {
        if (valeur == null) {
            throw new RegleMetierException(libelle + " est obligatoire");
        }
        return valeur;
    }

    // Texte obligatoire : retourne la valeur sans espaces superflus
    static String exigerTexte(String texte, String libelle, int longueurMax) {
        if (texte == null || texte.isBlank()) {
            throw new RegleMetierException(libelle + " est obligatoire");
        }
        String propre = texte.trim();
        verifierLongueur(propre, libelle, longueurMax);
        return propre;
    }

    // Texte facultatif : retourne null s'il est vide
    static String texteFacultatif(String texte, String libelle, int longueurMax) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        String propre = texte.trim();
        verifierLongueur(propre, libelle, longueurMax);
        return propre;
    }

    private static void verifierLongueur(String texte, String libelle, int longueurMax) {
        if (texte.length() > longueurMax) {
            throw new RegleMetierException(libelle + " ne doit pas dépasser " + longueurMax + " caractères");
        }
    }

    // ===== Nettoyage des champs avant validation =====

    static String nettoyer(String texte) {
        return texte == null ? null : texte.trim();
    }

    // Les champs facultatifs vides sont enregistrés à null
    static String nettoyerFacultatif(String texte) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        return texte.trim();
    }

    static String normaliserEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    // ===== Pagination =====

    static Pageable pagination(int page, int taille, Sort tri) {
        if (page < 0) {
            throw new RegleMetierException("Le numéro de page ne peut pas être négatif");
        }
        if (taille <= 0) {
            throw new RegleMetierException("La taille de page doit être strictement positive");
        }
        return PageRequest.of(page, taille, tri);
    }

    // Pour les repositories dont le tri est déjà défini par le nom de la méthode
    static Pageable pagination(int page, int taille) {
        return pagination(page, taille, Sort.unsorted());
    }

    // ===== Validation Jakarta =====

    // Valide un objet et regroupe les erreurs dans un seul message ; une propriété peut être ignorée
    // (le mot de passe n'est pas contrôlé lors d'une modification générale)
    static void valider(Validator validator, Object objet, String proprieteIgnoree) {
        List<String> messages = new ArrayList<String>();
        for (ConstraintViolation<Object> violation : validator.validate(objet)) {
            String chemin = violation.getPropertyPath().toString();
            if (chemin.equals(proprieteIgnoree)) {
                continue;
            }
            messages.add(chemin + " " + violation.getMessage());
        }
        if (!messages.isEmpty()) {
            Collections.sort(messages);
            throw new RegleMetierException("Données invalides : " + String.join(" ; ", messages));
        }
    }

    // ===== Mot de passe =====

    static void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.isBlank()) {
            throw new RegleMetierException("Le mot de passe est obligatoire");
        }
        if (motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new RegleMetierException(
                    "Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères");
        }
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > MOT_DE_PASSE_MAX_OCTETS) {
            throw new RegleMetierException("Le mot de passe ne doit pas dépasser "
                    + MOT_DE_PASSE_MAX_OCTETS + " octets (limite de BCrypt)");
        }
    }

    // ===== État d'un stage =====

    // Écriture pédagogique impossible sur un stage terminé ou annulé
    static void exigerStageOuvert(Stage stage) {
        if (stage.getStatut() == StatutStage.TERMINE || stage.getStatut() == StatutStage.ANNULE) {
            throw new RegleMetierException("Ce stage est terminé ou annulé : il n'est plus modifiable");
        }
    }

    static void exigerStageEnCours(Stage stage) {
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException("Le stage doit être en cours");
        }
    }
}
