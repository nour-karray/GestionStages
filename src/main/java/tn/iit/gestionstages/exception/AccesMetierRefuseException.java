package tn.iit.gestionstages.exception;

// Un acteur intervient sur un stage qui ne le concerne pas
public class AccesMetierRefuseException extends RuntimeException {

    public AccesMetierRefuseException(String message) {
        super(message);
    }
}
