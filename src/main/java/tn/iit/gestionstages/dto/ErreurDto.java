package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Format unique des erreurs de l'API. "champs" associe chaque champ invalide à son message
 * (vide si l'erreur ne concerne pas un champ précis).
 */
public record ErreurDto(LocalDateTime date, int statut, String erreur, String message, String chemin,
                        Map<String, String> champs) {
}
