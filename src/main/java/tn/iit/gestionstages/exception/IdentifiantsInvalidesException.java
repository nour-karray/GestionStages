package tn.iit.gestionstages.exception;

// Email inconnu, mot de passe incorrect ou compte désactivé (le message ne précise pas lequel)
public class IdentifiantsInvalidesException extends RuntimeException {

    public IdentifiantsInvalidesException(String message) {
        super(message);
    }
}
