package tn.iit.gestionstages.exception;

// La ressource demandée n'existe pas
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
