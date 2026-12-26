package tn.iit.gestionstages.dto;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/**
 * Page de résultats renvoyée au client : contenu converti en DTO et informations de pagination.
 */
public record PageDto<T>(List<T> contenu, int page, int taille, long totalElements, int totalPages) {

    // Taille maximale acceptée, pour qu'un client ne puisse pas demander toute la base en un appel
    public static final int TAILLE_MAX = 100;

    // Convertit une page d'entités en page de DTO
    public static <E, T> PageDto<T> depuis(Page<E> page, Function<E, T> conversion) {
        return new PageDto<T>(
                page.getContent().stream().map(conversion).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    public static int limiter(int taille) {
        return Math.min(taille, TAILLE_MAX);
    }
}
