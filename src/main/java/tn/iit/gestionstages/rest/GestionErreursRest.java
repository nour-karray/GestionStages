package tn.iit.gestionstages.rest;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import tn.iit.gestionstages.dto.ErreurDto;
import tn.iit.gestionstages.exception.AccesMetierRefuseException;
import tn.iit.gestionstages.exception.DonneeDupliqueeException;
import tn.iit.gestionstages.exception.IdentifiantsInvalidesException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;

/**
 * Traduit les exceptions en réponses JSON avec le bon code HTTP.
 * Limité au paquetage rest : les contrôleurs MVC (Thymeleaf) gardent leurs propres pages d'erreur.
 */
@RestControllerAdvice(basePackageClasses = GestionErreursRest.class)
public class GestionErreursRest {

    private static final Logger JOURNAL = LoggerFactory.getLogger(GestionErreursRest.class);

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<ErreurDto> nonConnecte(IdentifiantsInvalidesException e, HttpServletRequest requete) {
        return reponse(HttpStatus.UNAUTHORIZED, e.getMessage(), requete);
    }

    @ExceptionHandler(AccesMetierRefuseException.class)
    public ResponseEntity<ErreurDto> accesRefuse(AccesMetierRefuseException e, HttpServletRequest requete) {
        return reponse(HttpStatus.FORBIDDEN, e.getMessage(), requete);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDto> introuvable(RessourceIntrouvableException e, HttpServletRequest requete) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage(), requete);
    }

    @ExceptionHandler(DonneeDupliqueeException.class)
    public ResponseEntity<ErreurDto> doublon(DonneeDupliqueeException e, HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT, e.getMessage(), requete);
    }

    // La requête est bien formée mais une règle métier la refuse
    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDto> regleMetier(RegleMetierException e, HttpServletRequest requete) {
        return reponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage(), requete);
    }

    // Deux utilisateurs ont modifié la même ligne (colonne version)
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErreurDto> modificationConcurrente(OptimisticLockingFailureException e,
                                                             HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT,
                "Cette donnée vient d'être modifiée par quelqu'un d'autre : rechargez-la puis recommencez", requete);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurDto> contrainteBase(DataIntegrityViolationException e, HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT, "Cette donnée existe déjà ou est encore utilisée", requete);
    }

    // Échec des annotations de validation d'un DTO : un message par champ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDto> champsInvalides(MethodArgumentNotValidException e, HttpServletRequest requete) {
        Map<String, String> champs = new TreeMap<String, String>();
        for (FieldError erreur : e.getBindingResult().getFieldErrors()) {
            champs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage());
        }
        return reponse(HttpStatus.BAD_REQUEST, "Certains champs sont invalides", requete, champs);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurDto> jsonIllisible(HttpMessageNotReadableException e, HttpServletRequest requete) {
        return reponse(HttpStatus.BAD_REQUEST, "Le contenu JSON est absent ou mal formé", requete);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurDto> parametreInvalide(MethodArgumentTypeMismatchException e,
                                                       HttpServletRequest requete) {
        return reponse(HttpStatus.BAD_REQUEST, "Valeur invalide pour le paramètre " + e.getName(), requete);
    }

    // Autres cas : le code prévu par Spring s'il existe, sinon 500 sans détail technique pour le client
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurDto> autreErreur(Exception e, HttpServletRequest requete) {
        if (e instanceof ErrorResponse erreurSpring) {
            HttpStatus statut = HttpStatus.valueOf(erreurSpring.getStatusCode().value());
            return reponse(statut, "Requête invalide", requete);
        }
        JOURNAL.error("Erreur inattendue sur {}", requete.getRequestURI(), e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue", requete);
    }

    private ResponseEntity<ErreurDto> reponse(HttpStatus statut, String message, HttpServletRequest requete) {
        return reponse(statut, message, requete, Map.of());
    }

    private ResponseEntity<ErreurDto> reponse(HttpStatus statut, String message, HttpServletRequest requete,
                                              Map<String, String> champs) {
        ErreurDto corps = new ErreurDto(LocalDateTime.now(), statut.value(), statut.name(), message,
                requete.getRequestURI(), champs);
        return ResponseEntity.status(statut).body(corps);
    }
}
