package tn.iit.gestionstages.exception;

// L'opération demandée viole une règle métier
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
